/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ProductService
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo.modules.foundation.reference.application.service
 *
 * @Description : Declares the module-owned service for Product.
 */

package dz.sh.hyflo.modules.foundation.reference.application.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository.ProductRepository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
    private static final int PRODUCT_BATCH_LIMIT = 250;

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /** Resolves only explicitly supplied product references; missing or inactive rows have no code. */
    public Map<Long, String> activeCodes(Set<Long> ids) {
        if (ids.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new IllegalArgumentException("Invalid product reference batch");
        }
        if (ids.isEmpty()) {
            return Map.of();
        }
        var requested = List.copyOf(ids);
        var codes = new HashMap<Long, String>();
        for (int start = 0; start < requested.size(); start += PRODUCT_BATCH_LIMIT) {
            var batch = requested.subList(start, Math.min(start + PRODUCT_BATCH_LIMIT, requested.size()));
            for (var row : productRepository.findActiveCodes(batch)) {
                codes.put(row.getId(), row.getCode());
            }
        }
        return Map.copyOf(codes);
    }

    public record Entry(long id, String code, String ar, String fr, String en, boolean active) {}

    @Transactional(propagation = Propagation.MANDATORY)
    public List<Entry> facilityProducts(long after) {
        return productRepository.findByActiveTrueAndIdGreaterThanOrderById(after, org.springframework.data.domain.PageRequest.of(0, 101))
                .stream().map(r -> new Entry(r.getId(), r.getCode(), r.getNameAr(), r.getNameFr(), r.getNameEn(), r.isActive())).toList();
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Entry recordedProduct(long id) {
        return productRepository.findById(id).map(r -> new Entry(r.getId(), r.getCode(), r.getNameAr(), r.getNameFr(), r.getNameEn(), r.isActive())).orElse(null);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void requireActiveProduct(long id) {
        if (!productRepository.lockForFacility(id).orElseThrow(IllegalStateException::new).isActive())
            throw new IllegalStateException();
    }

    /** Recorded product references, including inactive references, for a bounded authorized register page. */
    @Transactional(readOnly = true, propagation = Propagation.MANDATORY)
    public Map<Long, Entry> recordedProducts(Set<Long> ids) {
        if (ids.size() > 100 || ids.stream().anyMatch(id -> id == null || id <= 0))
            throw new IllegalArgumentException("Invalid product reference batch");
        if (ids.isEmpty()) return Map.of();
        var result = new HashMap<Long, Entry>();
        for (var row : productRepository.findRegisterProducts(ids))
            result.put(row.getId(), new Entry(row.getId(), row.getCode(),
                    row.getNameAr(), row.getNameFr(), row.getNameEn(), row.isActive()));
        return Map.copyOf(result);
    }

}

/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TopologyProductReferences
 * @CreatedOn   : 12-31-2026
 * @UpdatedOn   : 12-31-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.application.service
 *
 * @Description : Resolves recorded product references in owner-contract batches.
 */

package dz.sh.hyflo.modules.engineering.topology.application.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import dz.sh.hyflo.modules.foundation.reference.application.service.ProductService;
import org.springframework.stereotype.Component;

@Component
public class TopologyProductReferences {
    private final ProductService products;

    public TopologyProductReferences(ProductService products) {
        this.products = products;
    }

    public Map<Long, String> codes(Set<Long> ids) {
        var result = new HashMap<Long, String>();
        resolve(ids).forEach((id, row) -> result.put(id, row.code()));
        return Map.copyOf(result);
    }

    // Call only with product IDs obtained from already admitted topology records.
    public Map<Long, ProductService.Entry> resolve(Set<Long> ids) {
        var requested = new ArrayList<>(ids);
        requested.removeIf(java.util.Objects::isNull);
        var result = new HashMap<Long, ProductService.Entry>();
        for (int start = 0; start < requested.size(); start += 100) {
            result.putAll(products.recordedProducts(new HashSet<>(
                    requested.subList(start, Math.min(start + 100, requested.size())))));
        }
        return Map.copyOf(result);
    }
}

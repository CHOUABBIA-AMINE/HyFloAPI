/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ProductRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for Product.
 */

package dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository;

import java.util.List;

import dz.sh.hyflo.modules.foundation.reference.domain.model.Product;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends Repository<Product, Long> {

    @Query("""
            select p.id as id, p.code as code
            from Product p
            where p.id in :ids and p.active = true
            """)
    List<ActiveProductCode> findActiveCodes(@Param("ids") List<Long> ids);

    interface ActiveProductCode {
        Long getId();
        String getCode();
    }

    java.util.List<Product> findByActiveTrueAndIdGreaterThanOrderById(long afterId, org.springframework.data.domain.Pageable page);
    java.util.Optional<Product> findById(long id);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select t from Product t where t.id = :id")
    java.util.Optional<Product> lockForFacility(long id);

    @Query("select p from Product p where p.id in :ids")
    List<Product> findRegisterProducts(@Param("ids") java.util.Set<Long> ids);

}

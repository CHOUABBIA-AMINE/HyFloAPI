/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityProductRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for FacilityProduct.
 */

package dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository;

import java.util.List;
import java.util.Set;

import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityProduct;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface FacilityProductRepository extends Repository<FacilityProduct, Long> {

    @Query("""
            select fp.id as id, fp.facility.id as facilityId, fp.productId as productId
            from FacilityProduct fp
            where fp.facility.id in :facilityIds and fp.id > :afterId
            order by fp.id
            """)
    List<FacilityProductReference> findPageReferences(@Param("facilityIds") Set<Long> facilityIds,
            @Param("afterId") long afterId, Pageable page);

    interface FacilityProductReference {
        Long getId();
        Long getFacilityId();
        Long getProductId();
    }

    FacilityProduct save(FacilityProduct link);
    void delete(FacilityProduct link);
    java.util.List<FacilityProduct> findByFacilityIdAndIdGreaterThanOrderById(long facilityId, long afterId,
            org.springframework.data.domain.Pageable page);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    java.util.Optional<FacilityProduct> findByFacilityIdAndId(long facilityId, long id);
}

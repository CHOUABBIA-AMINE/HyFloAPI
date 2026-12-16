/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityTypeRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for FacilityType.
 */

package dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityType;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface FacilityTypeRepository extends Repository<FacilityType, Long> {
    @Query("select t from FacilityType t left join fetch t.facilityCategory left join fetch t.graphicalSymbol where t.id > :afterId order by t.id")
    List<FacilityType> findClassificationPage(long afterId, Pageable page);

    @Query("select t from FacilityType t left join fetch t.facilityCategory left join fetch t.graphicalSymbol where t.code in :codes")
    List<FacilityType> findClassifications(Collection<String> codes);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from FacilityType t where t.id = :id")
    Optional<FacilityType> findForClassification(long id);

    FacilityType saveAndFlush(FacilityType type);
    void flush();

    boolean existsByGraphicalSymbol_Id(long symbolId);

    @Query("select t.graphicalSymbol.id as symbolId, count(t) as referenceCount from FacilityType t where t.graphicalSymbol.id in :ids group by t.graphicalSymbol.id")
    List<SymbolCount> countSymbolReferences(Collection<Long> ids);

    @Query("select t.code as typeCode, s.id as symbolId, s.version as symbolVersion from FacilityType t join t.graphicalSymbol s where t.code in :codes and t.active = true and s.active = true")
    List<SymbolReference> findActiveSymbolReferences(Collection<String> codes);

    interface SymbolReference {
        String getTypeCode();
        Long getSymbolId();
        long getSymbolVersion();
    }

    interface SymbolCount {
        Long getSymbolId();
        long getReferenceCount();
    }

    @Query("select t from FacilityType t left join fetch t.facilityCategory left join fetch t.graphicalSymbol where t.active = true and t.id > :afterId order by t.id")
    java.util.List<FacilityType> findByActiveTrueAndIdGreaterThanOrderById(long afterId, org.springframework.data.domain.Pageable page);
}

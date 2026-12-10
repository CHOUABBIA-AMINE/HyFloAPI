/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityCategoryRepository
 * @CreatedOn   : 12-10-2026
 * @UpdatedOn   : 12-10-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository
 *
 * @Description : Defines Assets-owned category queries and writes.
 */

package dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityCategory;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface FacilityCategoryRepository extends Repository<FacilityCategory, Long> {
    List<FacilityCategory> findByIdGreaterThanOrderByIdAsc(long afterId, Pageable page);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select category from FacilityCategory category where category.id = :id")
    Optional<FacilityCategory> findForAssignment(long id);

    FacilityCategory save(FacilityCategory category);
}

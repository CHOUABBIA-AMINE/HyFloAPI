/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AssetStatusRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for AssetStatus.
 */

package dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.assets.domain.model.AssetStatus;
import org.springframework.data.repository.Repository;

public interface AssetStatusRepository extends Repository<AssetStatus, Long> {

    java.util.List<AssetStatus> findByActiveTrueAndIdGreaterThanOrderById(long afterId, org.springframework.data.domain.Pageable page);
    java.util.Optional<AssetStatus> findById(long id);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select t from AssetStatus t where t.id = :id")
    java.util.Optional<AssetStatus> lockForFacility(long id);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select t from AssetStatus t where t.id = :id")
    java.util.Optional<AssetStatus> lockForEquipment(long id);
}

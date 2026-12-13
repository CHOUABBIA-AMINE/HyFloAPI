/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AssetLifecycleEventRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 12-13-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for AssetLifecycleEvent.
 */

package dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.assets.domain.model.AssetLifecycleEvent;
import java.time.Instant;
import org.springframework.data.repository.Repository;

public interface AssetLifecycleEventRepository extends Repository<AssetLifecycleEvent, Long> {

    AssetLifecycleEvent save(AssetLifecycleEvent row);

    boolean existsByEquipment_IdAndOccurredAtBefore(Long equipmentId, Instant boundary);
}

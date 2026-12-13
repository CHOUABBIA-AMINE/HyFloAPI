/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : EquipmentTypeRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for EquipmentType.
 */

package dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.assets.domain.model.EquipmentType;
import org.springframework.data.repository.Repository;

public interface EquipmentTypeRepository extends Repository<EquipmentType, Long> {

    java.util.Optional<EquipmentType> findById(Long id);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select t from EquipmentType t where t.id = :id")
    java.util.Optional<EquipmentType> lockForEquipment(long id);
    java.util.List<EquipmentType> findByActiveTrueAndIdGreaterThanOrderById(long after, org.springframework.data.domain.Pageable page);
}

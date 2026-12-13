/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : EquipmentModelRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for EquipmentModel.
 */

package dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.assets.domain.model.EquipmentModel;
import org.springframework.data.repository.Repository;

public interface EquipmentModelRepository extends Repository<EquipmentModel, Long> {

    java.util.Optional<EquipmentModel> findById(Long id);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select t from EquipmentModel t where t.id = :id")
    java.util.Optional<EquipmentModel> lockForEquipment(long id);
    @org.springframework.data.jpa.repository.Query("""
            select x from EquipmentModel x where x.equipmentType.id=:type and x.id > :cursor
            and (lower(x.code) like :prefix escape '!' or lower(x.name) like :prefix escape '!'
                or lower(x.modelNumber) like :prefix escape '!') order by x.id
            """)
    java.util.List<EquipmentModel> directory(long type, long cursor, String prefix, org.springframework.data.domain.Pageable page);
}

/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : EquipmentAttributeValueRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for EquipmentAttributeValue.
 */

package dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.assets.domain.model.EquipmentAttributeValue;
import org.springframework.data.repository.Repository;

public interface EquipmentAttributeValueRepository extends Repository<EquipmentAttributeValue, Long> {

    EquipmentAttributeValue save(EquipmentAttributeValue row);
    java.util.Optional<EquipmentAttributeValue> findByIdAndEquipmentId(long id, long equipment);
    java.util.List<EquipmentAttributeValue> findByEquipmentIdAndEquipmentAttributeDefinitionIdOrderByEffectiveFrom(long equipment, long definition);
    @org.springframework.data.jpa.repository.Query("""
            select v from EquipmentAttributeValue v where v.equipment.id=:equipment and v.id > :cursor
            and (:definition is null or v.equipmentAttributeDefinition.id=:definition) order by v.id
            """)
    java.util.List<EquipmentAttributeValue> history(long equipment, Long definition, long cursor, org.springframework.data.domain.Pageable page);
}

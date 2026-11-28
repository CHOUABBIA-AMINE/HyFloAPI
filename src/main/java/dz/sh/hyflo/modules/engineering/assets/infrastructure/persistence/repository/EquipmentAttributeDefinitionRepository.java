/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : EquipmentAttributeDefinitionRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for EquipmentAttributeDefinition.
 */

package dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.assets.domain.model.EquipmentAttributeDefinition;
import org.springframework.data.repository.Repository;

public interface EquipmentAttributeDefinitionRepository extends Repository<EquipmentAttributeDefinition, Long> {
}

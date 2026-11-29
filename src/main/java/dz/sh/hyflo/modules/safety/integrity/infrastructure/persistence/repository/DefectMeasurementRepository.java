/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : DefectMeasurementRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Safety / Integrity
 * @Package     : dz.sh.hyflo.modules.safety.integrity.infrastructure.persistence.repository
 *
 * @Description : Declares the owner repository for DefectMeasurement.
 */

package dz.sh.hyflo.modules.safety.integrity.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.safety.integrity.domain.model.DefectMeasurement;
import org.springframework.data.repository.Repository;

public interface DefectMeasurementRepository extends Repository<DefectMeasurement, Long> {
}

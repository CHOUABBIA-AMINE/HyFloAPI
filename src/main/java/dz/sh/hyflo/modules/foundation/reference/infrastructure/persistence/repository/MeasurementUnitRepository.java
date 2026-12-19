/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : MeasurementUnitRepository
 * @CreatedOn   : 11-25-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned persistence repository for MeasurementUnit.
 */

package dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementUnit;
import org.springframework.data.repository.Repository;
import java.util.Optional;

public interface MeasurementUnitRepository extends Repository<MeasurementUnit, Long> {
    Optional<MeasurementUnit> findById(Long id);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select t from MeasurementUnit t where t.id = :id")
    java.util.Optional<MeasurementUnit> lockForEquipment(long id);
    java.util.List<MeasurementUnit> findByMeasurementDomainIdAndActiveTrueAndIdGreaterThanOrderById(long domain, long after, org.springframework.data.domain.Pageable page);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select u from MeasurementUnit u where u.id = :id")
    Optional<MeasurementUnit> lockForTelemetry(long id);
}

/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : MeasurementMetricRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for MeasurementMetric.
 */

package dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementMetric;
import org.springframework.data.repository.Repository;
import java.util.Optional;

public interface MeasurementMetricRepository extends Repository<MeasurementMetric, Long> {
    Optional<MeasurementMetric> findById(Long id);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select m from MeasurementMetric m where m.id = :id")
    Optional<MeasurementMetric> lockForTelemetry(long id);
    java.util.List<MeasurementMetric> findByActiveTrueAndMeasurementDomainIsNotNullAndIdGreaterThanOrderById(long after, org.springframework.data.domain.Pageable page);
}

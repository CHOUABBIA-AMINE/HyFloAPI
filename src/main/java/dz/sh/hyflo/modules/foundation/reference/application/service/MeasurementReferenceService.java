/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : MeasurementReferenceService
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo.modules.foundation.reference.application.service
 *
 * @Description : Resolves persisted measurement identities and eligibility without exposing JPA entities.
 */

package dz.sh.hyflo.modules.foundation.reference.application.service;

import dz.sh.hyflo.modules.foundation.reference.contract.MeasurementReference;
import dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository.MeasurementMetricRepository;
import dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository.MeasurementUnitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MeasurementReferenceService {
    private final MeasurementMetricRepository metrics;
    private final MeasurementUnitRepository units;

    public MeasurementReferenceService(MeasurementMetricRepository metrics, MeasurementUnitRepository units) {
        this.metrics = metrics;
        this.units = units;
    }

    public MeasurementReference resolve(Long metricId, Long unitId, boolean newSelection) {
        return new MeasurementReference(resolveMetric(metricId, newSelection),
                unitId == null ? null : resolveUnit(unitId, newSelection));
    }

    public MeasurementReference.Metric resolveMetric(Long id, boolean newSelection) {
        requireId(id);
        var metric = metrics.findById(id).orElseThrow(() -> new IllegalArgumentException("Unknown measurement metric"));
        if (newSelection && !metric.isActive()) throw new IllegalArgumentException("Inactive measurement metric");
        var domain = metric.getMeasurementDomain();
        return new MeasurementReference.Metric(metric.getId(), domain == null ? null : domain.getId(),
                domain == null ? null : domain.getCode());
    }

    public MeasurementReference.Unit resolveUnit(Long id, boolean newSelection) {
        requireId(id);
        var unit = units.findById(id).orElseThrow(() -> new IllegalArgumentException("Unknown measurement unit"));
        if (newSelection && !unit.isActive()) throw new IllegalArgumentException("Inactive measurement unit");
        var domain = unit.getMeasurementDomain();
        return new MeasurementReference.Unit(unit.getId(), domain.getId(), domain.getCode(), unit.getCode());
    }

    private static void requireId(Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Positive reference identity required");
    }
}

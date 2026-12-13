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

    public record EquipmentUnit(long id, long domain, String code, String ar, String fr, String en,
            String symbol, boolean active) {}

    private EquipmentUnit project(dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementUnit unit) {
        return new EquipmentUnit(unit.getId(), unit.getMeasurementDomain().getId(), unit.getCode(),
                unit.getNameAr(), unit.getNameFr(), unit.getNameEn(), unit.getSymbol(), unit.isActive());
    }

    public java.util.List<EquipmentUnit> equipmentUnits(long domain, long after) {
        return units.findByMeasurementDomainIdAndActiveTrueAndIdGreaterThanOrderById(domain, after,
                org.springframework.data.domain.PageRequest.of(0, 101)).stream().map(this::project).toList();
    }

    public EquipmentUnit equipmentUnit(long id, Long selectionDomain) {
        if (selectionDomain == null) return units.findById(id).map(this::project).orElse(null);
        var unit = units.lockForEquipment(id).map(this::project)
                .orElseThrow(() -> new org.springframework.security.access.AccessDeniedException("Access denied"));
        if (!unit.active() || unit.domain() != selectionDomain) throw new IllegalStateException("Ineligible unit");
        return unit;
    }
}

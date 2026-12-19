/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ManualTelemetryService
 * @CreatedOn   : 12-19-2026
 * @UpdatedOn   : 12-19-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Operation / Telemetry
 * @Package     : dz.sh.hyflo.modules.operation.telemetry.application.service
 *
 * @Description : Coordinates authorized manual observations and immutable qualification evidence.
 */

package dz.sh.hyflo.modules.operation.telemetry.application.service;

import static dz.sh.hyflo.modules.foundation.identity.application.service.CapabilityManifest.*;

import dz.sh.hyflo.modules.coordination.audit.application.service.TelemetryOperationAuditService;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyOperatingScopeService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.identity.application.service.TelemetryAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.TelemetryAuthorizationService.Actor;
import dz.sh.hyflo.modules.foundation.reference.application.service.MeasurementReferenceService;
import dz.sh.hyflo.modules.foundation.reference.application.service.MeasurementReferenceService.TelemetryCatalogItem;
import dz.sh.hyflo.modules.foundation.reference.contract.MeasurementReference;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.*;
import dz.sh.hyflo.modules.operation.telemetry.infrastructure.persistence.repository.*;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.READ_COMMITTED)
public class ManualTelemetryService {
    private static final PageRequest WINDOW = PageRequest.of(0, 51);
    private static final PageRequest TWO = PageRequest.of(0, 2);
    private static final Set<String> DECISIONS = Set.of("ACCEPTED", "REJECTED");
    private static final String MANUAL = "MANUAL";
    private final TelemetryAuthorizationService authorization;
    private final TopologyOperatingScopeService topology;
    private final MeasurementReferenceService references;
    private final TelemetryOperationAuditService audit;
    private final DataSourceRepository sources;
    private final ReadingSourceNatureRepository natures;
    private final TelemetryPointRepository points;
    private final TelemetryPointBindingRepository bindings;
    private final TelemetryReadingRepository readings;
    private final TelemetryQualityAssessmentRepository assessments;
    private final TrustedTelemetryReadingRepository trusted;
    private final ValidationStatusRepository statuses;
    private final QualityFlagRepository flags;
    private final EntityManager persistence;

    public record Scope(CurrentIdentity principal, long company, long system) {}
    public record SourceCommand(String code, String ar, String fr, String en, long sourceNatureId, String reason) {}
    public record PointCommand(String code, String ar, String fr, String en, long sourceId, long metricId,
            long unitId, Instant effectiveFrom, Instant effectiveTo, String reason) {}
    public record CaptureCommand(long pointId, long bindingId, Instant sourceTimestamp, BigDecimal numericValue,
            long unitId, String pressureBasis, String volumeBasis, BigDecimal referenceTemperatureK,
            BigDecimal referencePressureBarAbsolute, String notes, String submissionId) {}
    public record AssessmentCommand(long validationStatusId, long qualityFlagId, String reason) {}
    public record CatalogItem(String id, String code, String label, boolean active) {}
    public record PointView(String pointId, String bindingId, String companyId, String pipelineSystemId,
            String code, String label, boolean active, Instant effectiveFrom, Instant effectiveTo,
            CatalogItem source, CatalogItem metric, CatalogItem unit, String sourceKind) {}
    public record AssessmentView(String id, Instant assessedAt, String assessedByActorId,
            String validationStatusId, String validationStatusCode, String qualityFlagId, String qualityFlagCode, String reason) {}
    public record ObservationView(String id, String companyId, String pipelineSystemId, String pointId,
            String bindingId, String sourceId, String sourceKind, String sourceCode, String metricId, String unitId,
            Instant sourceTimestamp, Instant recordedAt, Instant receivedAt, String numericValue, String pressureBasis,
            String volumeBasis, String referenceTemperatureK, String referencePressureBarAbsolute,
            String notes, String recordedByActorId, AssessmentView assessment, String trustedReadingId,
            String qualificationState) {}
    public record Page<T>(List<T> items, String nextAfterId) {}
    public record Mutation<T>(T value, boolean replay) {}
    private record Evidence(TelemetryQualityAssessment assessment, TrustedTelemetryReading trusted) {}
    private record Write(Actor actor, LocalDate day) {}
    private static Instant now() { return Instant.now().truncatedTo(ChronoUnit.MICROS); }
    private static LocalDate day() { return LocalDate.now(ZoneOffset.UTC); }
    private static AccessDeniedException denied() { return new AccessDeniedException("Access denied"); }
    private static IllegalStateException conflict() { return new IllegalStateException("Conflicting telemetry evidence"); }
    private static String id(Long value) { return value == null ? null : value.toString(); }
    private static String decimal(BigDecimal value) { return value == null ? null : value.stripTrailingZeros().toPlainString(); }
    private static boolean same(BigDecimal a, BigDecimal b) { return a == null ? b == null : b != null && a.compareTo(b) == 0; }
    private static String reason(String value) {
        if (value == null || value.isBlank() || value.length() > 255) throw new IllegalArgumentException("Invalid reason");
        return value.strip();
    }
    private static String label(String language, String code, String ar, String fr, String en) {
        String preferred = switch (language) { case "ar" -> ar; case "fr" -> fr; default -> en; };
        for (String name : new String[]{preferred, en, fr, ar}) if (name != null && !name.isBlank()) return name;
        return code;
    }
    private static CatalogItem item(Long key, String code, String ar, String fr, String en, boolean active, String lang) {
        return new CatalogItem(id(key), code, label(lang, code, ar, fr, en), active);
    }
    private static CatalogItem item(TelemetryCatalogItem value, String lang) {
        return item(value.id(), value.code(), value.ar(), value.fr(), value.en(), value.active(), lang);
    }
    private static CatalogItem item(DataSource value, String lang) {
        return item(value.getId(), value.getCode(), value.getNameAr(), value.getNameFr(), value.getNameEn(),
                value.isActive() && value.getReadingSourceNature().isActive(), lang);
    }
    private static <T> Page<T> page(List<T> rows, Function<T, String> key) {
        List<T> result = rows.stream().limit(50).toList();
        return new Page<>(result, rows.size() > 50 ? key.apply(result.getLast()) : null);
    }
    private Write begin(Scope scope, String permission) {
        var actor = authorization.write(scope.principal(), scope.company(), scope.system(), permission);
        LocalDate date = day();
        topology.lockTelemetrySystem(scope.company(), scope.system());
        actor = authorization.write(scope.principal(), scope.company(), scope.system(), permission);
        if (!date.equals(day())) throw denied();
        return new Write(actor, date);
    }
    private void finish(Scope scope, String permission, Write write) {
        if (!write.day().equals(day())) throw denied();
        topology.lockTelemetrySystem(scope.company(), scope.system());
        authorization.write(scope.principal(), scope.company(), scope.system(), permission);
        persistence.flush();
        authorization.write(scope.principal(), scope.company(), scope.system(), permission);
        if (!write.day().equals(day())) throw denied();
    }
    private void event(Scope scope, Write write, String action, String target, long key, String why, Map<String, String> details) {
        audit.record(action, target, key, scope.company(), scope.system(), write.actor().id(), write.actor().name(),
                why, now(), UUID.randomUUID().toString(), details);
    }
    private static boolean manual(DataSource source) {
        return source.getExternalSystemId() == null && MANUAL.equals(source.getReadingSourceNature().getCode());
    }
    private DataSource activeSource(Scope scope, long key) {
        var source = sources.lockOwned(key, scope.company()).orElseThrow(ManualTelemetryService::denied);
        if (!manual(source)) throw denied();
        var nature = natures.lockSelected(source.getReadingSourceNature().getId()).orElseThrow(ManualTelemetryService::conflict);
        if (!source.isActive() || !nature.isActive() || !MANUAL.equals(nature.getCode()))
            throw new IllegalArgumentException("Inactive source");
        return source;
    }
    public CatalogItem createSource(Scope scope, SourceCommand cmd) {
        var write = begin(scope, TELEMETRY_CONFIGURE);
        var nature = natures.lockSelected(cmd.sourceNatureId()).filter(n -> n.isActive() && MANUAL.equals(n.getCode()))
                .orElseThrow(() -> new IllegalArgumentException("Manual source nature required"));
        var source = sources.save(new DataSource(cmd.code(), cmd.ar(), cmd.fr(), cmd.en(), null, null, null,
                true, scope.company(), null, nature));
        event(scope, write, "source.create", "DataSource", source.getId(), reason(cmd.reason()),
                Map.of("sourceNatureId", id(nature.getId())));
        finish(scope, TELEMETRY_CONFIGURE, write);
        return item(source, "en");
    }
    public PointView createPoint(Scope scope, PointCommand cmd) {
        var write = begin(scope, TELEMETRY_CONFIGURE);
        var source = activeSource(scope, cmd.sourceId());
        var reference = references.lockTelemetryReference(cmd.metricId(), cmd.unitId());
        var point = points.save(new TelemetryPoint(cmd.code(), cmd.ar(), cmd.fr(), cmd.en(), "NUMERIC", null,
                true, cmd.unitId(), reference));
        var binding = bindings.save(new TelemetryPointBinding("PIPELINE_SYSTEM", cmd.effectiveFrom(),
                cmd.effectiveTo(), scope.system(), null, point, source));
        event(scope, write, "point.create", "TelemetryPoint", point.getId(), reason(cmd.reason()),
                Map.of("bindingId", id(binding.getId()), "sourceId", id(source.getId()),
                        "metricId", id(cmd.metricId()), "unitId", id(cmd.unitId())));
        finish(scope, TELEMETRY_CONFIGURE, write);
        return pointView(scope, binding, "en");
    }
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<CatalogItem> lookups(Scope scope, String catalog, long after, Long metricId, String lang) {
        authorization.read(scope.principal(), scope.company(), scope.system(), TELEMETRY_CONFIGURE);
        if (!"units".equals(catalog) && metricId != null) throw new IllegalArgumentException("Unexpected metric selector");
        List<CatalogItem> rows = switch (catalog) {
            case "source-natures" -> natures.findByCodeAndActiveTrueAndIdGreaterThanOrderById(MANUAL, after, WINDOW)
                    .stream().filter(n -> MANUAL.equals(n.getCode())).map(n -> item(n.getId(), n.getCode(),
                            n.getNameAr(), n.getNameFr(), n.getNameEn(), n.isActive(), lang)).toList();
            case "sources" -> sources.manualSources(scope.company(), after, WINDOW).stream()
                    .filter(ManualTelemetryService::manual).map(s -> item(s, lang)).toList();
            case "metrics" -> references.telemetryMetrics(after).stream().map(m -> item(m, lang)).toList();
            case "units" -> {
                if (metricId == null) throw new IllegalArgumentException("Metric required");
                yield references.telemetryUnits(metricId, after).stream().map(m -> item(m, lang)).toList();
            }
            case "quality-flags" -> flags.findByActiveTrueAndIdGreaterThanOrderById(after, WINDOW).stream()
                    .map(q -> item(q.getId(), q.getCode(), q.getNameAr(), q.getNameFr(), q.getNameEn(), q.isActive(), lang)).toList();
            case "validation-statuses" -> statuses.findByCodeInAndActiveTrueAndIdGreaterThanOrderById(DECISIONS, after, WINDOW)
                    .stream().filter(s -> DECISIONS.contains(s.getCode())).map(s -> item(s.getId(), s.getCode(),
                            s.getNameAr(), s.getNameFr(), s.getNameEn(), s.isActive(), lang)).toList();
            default -> throw new IllegalArgumentException("Invalid catalog");
        };
        return page(rows, CatalogItem::id);
    }
    private PointView pointView(Scope scope, TelemetryPointBinding binding, String lang) {
        var point = binding.getTelemetryPoint();
        var source = binding.getDataSource();
        if (!manual(source) || !Objects.equals(source.getOwnerOrganizationUnitId(), scope.company())
                || !"PIPELINE_SYSTEM".equals(binding.getTargetTypeCode()) || binding.getTopologyRevisionId() != null || !Objects.equals(binding.getTargetId(), scope.system())
                || !"NUMERIC".equals(point.getValueType()) || point.getMeasurementUnitId() == null) throw denied();
        var metric = item(references.telemetryMetricItem(point.getMeasurementMetricId()), lang);
        var unit = item(references.telemetryUnitItem(point.getMeasurementUnitId()), lang);
        return new PointView(id(point.getId()), id(binding.getId()), id(scope.company()), id(scope.system()),
                point.getCode(), label(lang, point.getCode(), point.getNameAr(), point.getNameFr(), point.getNameEn()),
                point.isActive() && source.isActive() && source.getReadingSourceNature().isActive() && metric.active() && unit.active(),
                binding.getEffectiveFrom(), binding.getEffectiveTo(), item(source, lang), metric, unit, MANUAL);
    }
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<PointView> pointPage(Scope scope, long after, String lang) {
        authorization.points(scope.principal(), scope.company(), scope.system());
        var at = now();
        var rows = bindings.currentPoints(scope.system(), scope.company(), at, after, WINDOW);
        var result = new ArrayList<PointView>();
        for (var b : rows) {
            requireEffective(b, at);
            result.add(pointView(scope, b, lang));
        }
        return page(result, PointView::pointId);
    }
    private TelemetryPointBinding selected(Scope scope, long point, long binding) {
        var b = bindings.selected(point, binding, scope.system(), scope.company()).orElseThrow(ManualTelemetryService::denied);
        if (!manual(b.getDataSource()) || !"PIPELINE_SYSTEM".equals(b.getTargetTypeCode()) || b.getTopologyRevisionId() != null
                || !"NUMERIC".equals(b.getTelemetryPoint().getValueType())) throw denied();
        return b;
    }
    private void requireEffective(TelemetryPointBinding binding, Instant at) {
        var selected = bindings.effective(binding.getTelemetryPoint().getId(), at, TWO);
        if (selected.isEmpty() || !selected.getFirst().getId().equals(binding.getId())) {
            if (selected.size() > 1) throw conflict();
            throw new IllegalArgumentException("Binding not effective");
        }
        if (selected.size() != 1) throw conflict();
    }
    private MeasurementReference admission(Scope scope, TelemetryPointBinding binding, Instant at, long unit) {
        var point = binding.getTelemetryPoint();
        activeSource(scope, binding.getDataSource().getId());
        if (!point.isActive() || !Objects.equals(point.getMeasurementUnitId(), unit))
            throw new IllegalArgumentException("Ineligible measurement point or unit");
        requireEffective(binding, at);
        return references.lockTelemetryReference(point.getMeasurementMetricId(), unit);
    }
    private static boolean exact(TelemetryReading raw, CaptureCommand cmd, long actor) {
        return Objects.equals(raw.getRecordedByActorId(), actor)
                && raw.getTelemetryIngestionBatch() == null && raw.getSourceTelemetryReading() == null
                && raw.getSourceSequenceNumber() == null && raw.getCalculationMethod() == null
                && raw.getPeriodStart() == null && raw.getPeriodEnd() == null
                && raw.getSourceTimestamp().equals(cmd.sourceTimestamp()) && same(raw.getNumericValue(), cmd.numericValue())
                && Objects.equals(raw.getMeasurementUnitId(), cmd.unitId())
                && Objects.equals(raw.getPressureBasis(), cmd.pressureBasis())
                && Objects.equals(raw.getVolumeBasis(), cmd.volumeBasis())
                && same(raw.getReferenceTemperatureK(), cmd.referenceTemperatureK())
                && same(raw.getReferencePressureBarAbsolute(), cmd.referencePressureBarAbsolute())
                && Objects.equals(raw.getNotes(), cmd.notes()) && Objects.equals(raw.getCorrelationId(), cmd.submissionId());
    }
    public Mutation<ObservationView> capture(Scope scope, CaptureCommand cmd) {
        var write = begin(scope, TELEMETRY_CAPTURE);
        selected(scope, cmd.pointId(), cmd.bindingId());
        points.lockSelected(cmd.pointId()).orElseThrow(ManualTelemetryService::denied);
        var binding = selected(scope, cmd.pointId(), cmd.bindingId());
        var replay = readings.replay(binding.getId(), cmd.submissionId(), TWO);
        if (!replay.isEmpty()) {
            if (replay.size() != 1 || !exact(replay.getFirst(), cmd, write.actor().id())) throw conflict();
            var raw = replay.getFirst();
            var result = observation(scope, raw, false);
            finish(scope, TELEMETRY_CAPTURE, write);
            return new Mutation<>(result, true);
        }
        var reference = admission(scope, binding, cmd.sourceTimestamp(), cmd.unitId());
        var instant = now();
        if (cmd.sourceTimestamp().isAfter(instant)) throw new IllegalArgumentException("Future observation");
        var raw = readings.save(new TelemetryReading(LocalDate.ofInstant(cmd.sourceTimestamp(), ZoneOffset.UTC),
                cmd.sourceTimestamp(), instant, instant, null, null, null, cmd.submissionId(), cmd.numericValue(),
                null, null, cmd.pressureBasis(), cmd.volumeBasis(), cmd.referenceTemperatureK(), cmd.referencePressureBarAbsolute(),
                cmd.notes(), null, null, cmd.unitId(), null, write.actor().id(), write.actor().employeeId(),
                binding, null, null, null, null, null, reference));
        event(scope, write, "observation.capture", "TelemetryReading", raw.getId(), "Manual observation",
                Map.of("bindingId", id(binding.getId()), "submissionId", cmd.submissionId()));
        finish(scope, TELEMETRY_CAPTURE, write);
        return new Mutation<>(observation(scope, raw, false), false);
    }
    private TelemetryReading selectedReading(Scope scope, long reading) {
        return readings.selected(reading, scope.system(), scope.company()).orElseThrow(ManualTelemetryService::denied);
    }
    private Evidence evidence(TelemetryReading raw) {
        var decisions = assessments.findByTelemetryReadingIdOrderById(raw.getId(), TWO);
        var snapshots = trusted.findByTelemetryReadingIdOrderById(raw.getId(), TWO);
        if (decisions.size() > 1 || snapshots.size() > 1) throw conflict();
        if (decisions.isEmpty()) {
            if (!snapshots.isEmpty()) throw conflict();
            return new Evidence(null, null);
        }
        var assessed = decisions.getFirst();
        String decision = assessed.getValidationStatus().getCode();
        if (!DECISIONS.contains(decision) || Objects.equals(assessed.getAssessedByActorId(), raw.getRecordedByActorId())) throw conflict();
        if ("REJECTED".equals(decision)) {
            if (!snapshots.isEmpty()) throw conflict();
            return new Evidence(assessed, null);
        }
        if (snapshots.size() != 1 || "REJECTED".equals(assessed.getQualityFlag().getCode())) throw conflict();
        var snapshot = snapshots.getFirst();
        if (!Objects.equals(snapshot.getTelemetryQualityAssessment().getId(), assessed.getId())
                || !same(snapshot.getNumericValue(), raw.getNumericValue())
                || snapshot.getTextValue() != null || snapshot.getBooleanValue() != null
                || !Objects.equals(snapshot.getMeasurementUnitId(), raw.getMeasurementUnitId())
                || !Objects.equals(snapshot.getPressureBasis(), raw.getPressureBasis())
                || !Objects.equals(snapshot.getVolumeBasis(), raw.getVolumeBasis())
                || !same(snapshot.getReferenceTemperatureK(), raw.getReferenceTemperatureK())
                || !same(snapshot.getReferencePressureBarAbsolute(), raw.getReferencePressureBarAbsolute())
                || snapshot.getTrustedAt().isBefore(assessed.getAssessedAt()) || assessed.getAssessedAt().isBefore(raw.getReceivedAt()))
            throw conflict();
        return new Evidence(assessed, snapshot);
    }
    public Mutation<ObservationView> assess(Scope scope, long readingId, AssessmentCommand cmd) {
        var write = begin(scope, TELEMETRY_QUALIFY);
        var initial = selectedReading(scope, readingId);
        long pointId = initial.getTelemetryPointBinding().getTelemetryPoint().getId();
        points.lockSelected(pointId).orElseThrow(ManualTelemetryService::denied);
        var raw = selectedReading(scope, readingId);
        if (Objects.equals(raw.getRecordedByActorId(), write.actor().id())) throw denied();
        var previous = evidence(raw);
        String why = reason(cmd.reason());
        if (previous.assessment() != null) {
            var a = previous.assessment();
            if (!Objects.equals(a.getAssessedByActorId(), write.actor().id())
                    || !Objects.equals(a.getValidationStatus().getId(), cmd.validationStatusId())
                    || !Objects.equals(a.getQualityFlag().getId(), cmd.qualityFlagId())
                    || !Objects.equals(a.getReason(), why)) throw conflict();
            var result = observation(scope, raw);
            finish(scope, TELEMETRY_QUALIFY, write);
            return new Mutation<>(result, true);
        }
        var binding = selected(scope, pointId, raw.getTelemetryPointBinding().getId());
        if (raw.getMeasurementUnitId() == null) throw conflict();
        var reference = admission(scope, binding, raw.getSourceTimestamp(), raw.getMeasurementUnitId());
        reference.requireNumeric(raw.getMeasurementUnitId(), raw.getPressureBasis(), raw.getVolumeBasis(),
                raw.getReferenceTemperatureK(), MeasurementReference.barAbsoluteToPa(raw.getReferencePressureBarAbsolute()));
        var status = statuses.lockSelected(cmd.validationStatusId()).filter(s -> s.isActive() && DECISIONS.contains(s.getCode()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid validation status"));
        var quality = flags.lockSelected(cmd.qualityFlagId()).filter(QualityFlag::isActive)
                .orElseThrow(() -> new IllegalArgumentException("Invalid quality flag"));
        boolean accepted = "ACCEPTED".equals(status.getCode());
        if (accepted && "REJECTED".equals(quality.getCode())) throw new IllegalArgumentException("Rejected quality");
        var instant = now();
        var assessed = assessments.save(new TelemetryQualityAssessment(null, instant, why, write.actor().id(),
                write.actor().employeeId(), null, raw, status, quality));
        var fields = new LinkedHashMap<String,String>();
        fields.put("assessmentId", id(assessed.getId()));
        fields.put("validationStatusId", id(status.getId()));
        fields.put("qualityFlagId", id(quality.getId()));
        if (accepted) {
            var snapshot = trusted.save(new TrustedTelemetryReading(instant, raw.getNumericValue(), null, null,
                    raw.getPressureBasis(), raw.getVolumeBasis(), raw.getReferenceTemperatureK(),
                    raw.getReferencePressureBarAbsolute(), raw.getMeasurementUnitId(), raw, assessed));
            fields.put("trustedReadingId", id(snapshot.getId()));
        }
        event(scope, write, "observation.assess", "TelemetryReading", raw.getId(), why, fields);
        finish(scope, TELEMETRY_QUALIFY, write);
        return new Mutation<>(observation(scope, raw), false);
    }
    private ObservationView observation(Scope scope, TelemetryReading raw) { return observation(scope, raw, true); }
    // Capture replay returns the original entry result, not another user's later quality decision.
    private ObservationView observation(Scope scope, TelemetryReading raw, boolean includeAssessment) {
        var binding = raw.getTelemetryPointBinding();
        var point = binding.getTelemetryPoint();
        var source = binding.getDataSource();
        if (!manual(source) || !Objects.equals(source.getOwnerOrganizationUnitId(), scope.company())
                || !"PIPELINE_SYSTEM".equals(binding.getTargetTypeCode()) || binding.getTopologyRevisionId() != null || !Objects.equals(binding.getTargetId(), scope.system())
                || !"NUMERIC".equals(point.getValueType()) || raw.getNumericValue() == null || raw.getMeasurementUnitId() == null
                || !Objects.equals(raw.getMeasurementUnitId(), point.getMeasurementUnitId()) || raw.getRecordedByActorId() == null
                || raw.getTelemetryIngestionBatch() != null || raw.getSourceTelemetryReading() != null
                || raw.getSourceSequenceNumber() != null || raw.getCalculationMethod() != null
                || raw.getPeriodStart() != null || raw.getPeriodEnd() != null) throw denied();
        requireEffective(binding, raw.getSourceTimestamp());
        var e = evidence(raw);
        if (!includeAssessment) e = new Evidence(null, null);
        var a = e.assessment();
        var assessment = a == null ? null : new AssessmentView(id(a.getId()), a.getAssessedAt(),
                id(a.getAssessedByActorId()), id(a.getValidationStatus().getId()), a.getValidationStatus().getCode(),
                id(a.getQualityFlag().getId()), a.getQualityFlag().getCode(), a.getReason());
        return new ObservationView(id(raw.getId()), id(scope.company()), id(scope.system()), id(point.getId()),
                id(binding.getId()), id(source.getId()), MANUAL, source.getCode(), id(point.getMeasurementMetricId()),
                id(raw.getMeasurementUnitId()), raw.getSourceTimestamp(), raw.getRecordedAt(), raw.getReceivedAt(),
                decimal(raw.getNumericValue()), raw.getPressureBasis(), raw.getVolumeBasis(), decimal(raw.getReferenceTemperatureK()),
                decimal(raw.getReferencePressureBarAbsolute()), raw.getNotes(), id(raw.getRecordedByActorId()),
                assessment, e.trusted() == null ? null : id(e.trusted().getId()), a == null ? "PENDING" : a.getValidationStatus().getCode());
    }
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public ObservationView detail(Scope scope, long reading) {
        authorization.read(scope.principal(), scope.company(), scope.system(), TELEMETRY_READ);
        return observation(scope, selectedReading(scope, reading));
    }
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<ObservationView> observations(Scope scope, long after, Long point) {
        authorization.read(scope.principal(), scope.company(), scope.system(), TELEMETRY_READ);
        if (point != null && bindings.admittedPoint(point, scope.system(), scope.company()) == 0) throw denied();
        return page(readings.observations(scope.system(), scope.company(), after, point, WINDOW).stream()
                .map(r -> observation(scope, r)).toList(), ObservationView::id);
    }
}

/**
 * @Project : HyFloAPI
 * @Product : Hydrocarbon Flow Management Platform
 * @Author : OpenAI Codex
 * @Owner : SONATRACH / TRC : Digitalization Initiative
 * @Name : MonitoringAlarmEvidence
 * @CreatedOn : 12-20-2026
 * @UpdatedOn : 12-20-2026
 *
 * @Type        : Interface
 * @Layer       : Service
 * @Module      : Modules / Safety / Alarm
 * @Package     : dz.sh.hyflo.modules.safety.alarm.application.service
 *
 * @Description : R11 monitoring alarm evidence contract.
 */

package dz.sh.hyflo.modules.safety.alarm.application.service;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Scalar, retained R10 evidence supplied by the Monitoring owner. */
public interface MonitoringAlarmEvidence {
    record Source(long candidateId,long evaluationId,long ruleId,long thresholdId,int revisionNumber,
            long trustedReadingId,long rawReadingId,long assessmentId,long pointId,long bindingId,long unitId,
            BigDecimal value,BigDecimal lower,BigDecimal upper,BigDecimal tolerance,String pressureBasis,
            Instant observedAt,Instant evaluatedAt,String outcome,String severity,String eventKey,String correlation) {}
    List<Source> page(CurrentIdentity principal,long company,long system,long after,int limit);
    Optional<Source> selected(CurrentIdentity principal,long company,long system,long candidate);
}

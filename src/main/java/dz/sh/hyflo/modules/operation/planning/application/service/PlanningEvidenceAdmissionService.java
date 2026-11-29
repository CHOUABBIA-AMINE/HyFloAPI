/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PlanningEvidenceAdmissionService
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Operation / Planning
 * @Package     : dz.sh.hyflo.modules.operation.planning.application.service
 *
 * @Description : Checks nomination scope, approval and pinned topology.
 */

package dz.sh.hyflo.modules.operation.planning.application.service;

import dz.sh.hyflo.modules.coordination.workflow.application.service.WorkflowDecisionEvidenceService;
import dz.sh.hyflo.modules.coordination.workflow.application.service.WorkflowDecisionEvidenceService.DecisionRequest;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyRevisionEvidenceService;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyRevisionEvidenceService.RevisionRequest;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyRevisionEvidenceService.Subject;
import dz.sh.hyflo.modules.foundation.identity.application.service.EffectiveAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.reference.application.service.MeasurementReferenceService;
import dz.sh.hyflo.modules.operation.planning.infrastructure.persistence.repository.NominationRepository;
import dz.sh.hyflo.modules.operation.planning.infrastructure.persistence.repository.PlanRevisionRepository;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true, propagation = Propagation.MANDATORY)
public class PlanningEvidenceAdmissionService {
    private final NominationRepository nominations;
    private final PlanRevisionRepository revisions;
    private final EffectiveAuthorizationService authorization;
    private final TopologyRevisionEvidenceService topology;
    private final WorkflowDecisionEvidenceService workflow;
    private final MeasurementReferenceService measurements;

    public PlanningEvidenceAdmissionService(NominationRepository nominations, PlanRevisionRepository revisions,
            EffectiveAuthorizationService authorization, TopologyRevisionEvidenceService topology,
            WorkflowDecisionEvidenceService workflow, MeasurementReferenceService measurements) {
        this.nominations = nominations;
        this.revisions = revisions;
        this.authorization = authorization;
        this.topology = topology;
        this.workflow = workflow;
        this.measurements = measurements;
    }

    public record NominationRequest(CurrentIdentity principal, long companyId, String permission,
            long nominationId, RevisionRequest topology, DecisionRequest approval) { }

    public record AdmittedNomination(long nominationId, long planRevisionId, long workflowHistoryId,
            long topologyRevisionId, long productId, long sourceId, long destinationId) { }

    public AdmittedNomination requireNomination(NominationRequest request) {
        authorization.requireCompanyPermission(request.principal(), request.companyId(), request.permission());
        var pin = request.topology();
        var approval = request.approval();
        if (pin == null || approval == null || pin.companyId() != request.companyId()
                || approval.companyId() != request.companyId() || !request.principal().equals(pin.principal())
                || !request.principal().equals(approval.principal()) || !"planning".equals(approval.owningModule())
                || !"OPERATIONAL_PLAN".equals(approval.targetKind())) {
            throw invalid();
        }

        var nomination = nominations.findById(request.nominationId()).orElseThrow(PlanningEvidenceAdmissionService::invalid);
        var revision = revisions.findById(nomination.getPlanRevision().getId()).orElseThrow(PlanningEvidenceAdmissionService::invalid);
        var plan = revision.getOperationalPlan();
        var period = plan.getPlanningPeriod();
        if (plan.getId() != approval.targetId()
                || plan.getOwnerOrganizationUnitId() != request.companyId()
                || period.getOwnerOrganizationUnitId() != request.companyId()
                || revision.getApprovedAt() == null || revision.getApprovedByActorId() == null
                || !revision.getPlanStatus().isActive()
                || !Objects.equals(revision.getWorkflowInstanceId(), approval.instanceId())
                || !Integer.toString(revision.getRevisionNumber()).equals(approval.targetRevision())
                || nomination.getPeriodStart().isBefore(period.getPeriodStart())
                || nomination.getPeriodEnd().isAfter(period.getPeriodEnd())
                || !Objects.equals(nomination.getProductId(), plan.getProductId())
                || !"TOPOLOGY_NODE".equals(nomination.getSourceTypeCode())
                || !"TOPOLOGY_NODE".equals(nomination.getDestinationTypeCode())
                || nomination.getSourceId().equals(nomination.getDestinationId())) {
            throw invalid();
        }

        var published = topology.requirePublished(pin);
        if (!published.members().contains(new Subject(plan.getTargetTypeCode(), plan.getTargetId()))
                || !published.members().contains(new Subject("TOPOLOGY_NODE", nomination.getSourceId()))
                || !published.members().contains(new Subject("TOPOLOGY_NODE", nomination.getDestinationId()))) {
            throw invalid();
        }
        requireUnits(nomination.getQuantityUnitId(), nomination.getRateUnitId());
        var decision = workflow.requireDecision(approval);
        if (revision.getApprovedByActorId() != decision.actorId()
                || decision.decidedAt().isAfter(revision.getApprovedAt())) {
            throw invalid();
        }
        return new AdmittedNomination(nomination.getId(), revision.getId(), decision.historyId(),
                published.revisionId(), nomination.getProductId(), nomination.getSourceId(), nomination.getDestinationId());
    }

    private void requireUnits(Long quantityId, Long rateId) {
        String quantity = measurements.resolveUnit(quantityId, true).domainCode();
        String rate = rateId == null ? null : measurements.resolveUnit(rateId, true).domainCode();
        if (!switch (quantity) {
            case "VOLUME" -> rate == null || rate.equals("VOLUMETRIC_FLOW");
            case "MASS" -> rate == null || rate.equals("MASS_FLOW");
            default -> false;
        }) {
            throw invalid();
        }
    }

    private static IllegalArgumentException invalid() {
        return new IllegalArgumentException("Invalid nomination evidence");
    }
}

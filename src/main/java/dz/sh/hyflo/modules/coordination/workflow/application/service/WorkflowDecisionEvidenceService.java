/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : WorkflowDecisionEvidenceService
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Coordination / Workflow
 * @Package     : dz.sh.hyflo.modules.coordination.workflow.application.service
 *
 * @Description : Checks exact workflow decisions against current issuer authority.
 */

package dz.sh.hyflo.modules.coordination.workflow.application.service;

import dz.sh.hyflo.modules.coordination.workflow.infrastructure.persistence.repository.WorkflowStateHistoryRepository;
import dz.sh.hyflo.modules.foundation.identity.application.service.EffectiveAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import java.time.Instant;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true, propagation = Propagation.MANDATORY)
public class WorkflowDecisionEvidenceService {
    private final WorkflowStateHistoryRepository history;
    private final EffectiveAuthorizationService authorization;

    public WorkflowDecisionEvidenceService(WorkflowStateHistoryRepository history,
            EffectiveAuthorizationService authorization) {
        this.history = history;
        this.authorization = authorization;
    }

    /** Only an authorized resource owner can supply the company and target scope. */
    public record DecisionRequest(CurrentIdentity principal, long companyId, String permission, long instanceId,
            String owningModule, String targetKind, long targetId, String targetRevision, String decisionCode,
            boolean independentApproval) { }

    public record VerifiedDecision(long historyId, long instanceId, long actorId, Instant decidedAt) { }

    public VerifiedDecision requireDecision(DecisionRequest request) {
        authorization.requireCompanyPermission(request.principal(), request.companyId(), request.permission());
        var events = history.findByWorkflowInstance_IdOrderBySequence(request.instanceId());
        if (events.isEmpty()) {
            throw invalid();
        }
        var last = events.getLast();
        var instance = last.getWorkflowInstance();
        var definition = instance.getWorkflowDefinition();
        var type = definition.getWorkflowTargetType();
        var transition = last.getWorkflowTransition();
        var state = instance.getWorkflowState();
        if (!Objects.equals(type.getOwningModule(), request.owningModule())
                || !Objects.equals(type.getCode(), request.targetKind()) || instance.getTargetId() != request.targetId()
                || !Objects.equals(instance.getTargetRevisionReference(), request.targetRevision())
                || !Objects.equals(transition.getWorkflowDecisionType().getCode(), request.decisionCode())
                || !definition.getId().equals(transition.getWorkflowDefinition().getId())
                || !state.isTerminal() || !state.getId().equals(transition.getToWorkflowState().getId())
                || instance.getCompletedAt() == null || last.getDecidedAt().isAfter(instance.getCompletedAt())
                || last.getDecidedByActorId() != request.principal().userId()
                || (request.independentApproval() && last.getDecidedByActorId() == instance.getInitiatedByActorId())) {
            throw invalid();
        }
        return new VerifiedDecision(last.getId(), instance.getId(), last.getDecidedByActorId(), last.getDecidedAt());
    }

    private static IllegalArgumentException invalid() {
        return new IllegalArgumentException("Invalid workflow decision evidence");
    }
}

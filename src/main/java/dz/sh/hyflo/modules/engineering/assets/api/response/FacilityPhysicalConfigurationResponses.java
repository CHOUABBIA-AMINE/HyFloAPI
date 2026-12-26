/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityPhysicalConfigurationResponses
 * @CreatedOn   : 26-12-2026
 * @UpdatedOn   : 26-12-2026
 *
 * @Type        : Class
 * @Layer       : API
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.api.response
 *
 * @Description : Exposes admitted physical configuration snapshots and revision history.
 */

package dz.sh.hyflo.modules.engineering.assets.api.response;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class FacilityPhysicalConfigurationResponses {
    private FacilityPhysicalConfigurationResponses() {}

    public record Port(
            String portId,
            String code,
            String direction,
            String compatibilityKey,
            boolean required) {}

    public record Member(
            String installationId,
            String equipmentId,
            List<Port> ports) {}

    public record Endpoint(String installationId, String portId) {}

    public record Hydraulic(Endpoint source, Endpoint target) {}

    public record Mechanical(String driverInstallationId, String drivenInstallationId) {}

    public record Graph(
            List<Member> members,
            List<Hydraulic> hydraulic,
            List<Mechanical> mechanical) {}

    public record Snapshot(
            String facilityId,
            String version,
            String revisionId,
            String revisionNumber,
            String completeness,
            String reason,
            Instant createdAt,
            LocalDate effectiveDate,
            String actorId,
            Graph graph) {}

    public record Page(List<Snapshot> items, String nextAfterId) {}
}

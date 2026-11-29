/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : EngineeringTargetKind
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Contract
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.contract
 *
 * @Description : Defines the existing Engineering subject discriminator vocabulary.
 */

package dz.sh.hyflo.modules.engineering.topology.contract;

import java.util.Set;

public final class EngineeringTargetKind {
    private static final Set<String> TOPOLOGY = Set.of("PIPELINE_SYSTEM", "PIPELINE", "PIPELINE_SEGMENT", "TOPOLOGY_NODE");
    private static final Set<String> KINDS = Set.of("PIPELINE_SYSTEM", "PIPELINE", "PIPELINE_SEGMENT",
            "TOPOLOGY_NODE", "FACILITY", "EQUIPMENT");

    private EngineeringTargetKind() { }

    public static boolean supports(String code) {
        return code != null && KINDS.contains(code);
    }

    public static boolean isTopology(String code) {
        return code != null && TOPOLOGY.contains(code);
    }
}

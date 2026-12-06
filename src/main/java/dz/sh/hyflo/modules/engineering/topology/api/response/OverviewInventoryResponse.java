/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : OverviewInventoryResponse
 * @CreatedOn   : 12-06-2026
 * @UpdatedOn   : 12-06-2026
 *
 * @Type        : Record
 * @Layer       : API Response
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.api.response
 *
 * @Description : Carries scoped inventory totals and the inventory date.
 */

package dz.sh.hyflo.modules.engineering.topology.api.response;

import java.time.LocalDate;

public record OverviewInventoryResponse(String scopeId, LocalDate asOfDate, long pipelineSystems, long pipelines,
        long stations, long inletTerminals, long outletTerminals) {}

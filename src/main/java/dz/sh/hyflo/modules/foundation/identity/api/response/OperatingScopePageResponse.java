/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : OperatingScopePageResponse
 * @CreatedOn   : 12-05-2026
 * @UpdatedOn   : 12-05-2026
 *
 * @Type        : Record
 * @Layer       : API Response
 * @Module      : Modules / Foundation / Identity
 * @Package     : dz.sh.hyflo.modules.foundation.identity.api.response
 *
 * @Description : Returns a bounded page of operating scopes.
 */

package dz.sh.hyflo.modules.foundation.identity.api.response;

import java.util.List;

public record OperatingScopePageResponse(List<Item> items, String nextAfterId) {
    public record Item(String scopeId, String label) {}
    public record CompanyItem(String scopeId, String label, boolean network, boolean overviewInventory) {}
    public record CompanyPage(List<CompanyItem> items, String nextAfterId) {}
}

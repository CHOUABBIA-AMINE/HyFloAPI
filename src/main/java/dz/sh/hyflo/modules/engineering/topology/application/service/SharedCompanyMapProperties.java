/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : SharedCompanyMapProperties
 * @CreatedOn   : 12-09-2026
 * @UpdatedOn   : 12-09-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.application.service
 *
 * @Description : Binds approved company map feature codes.
 */

package dz.sh.hyflo.modules.engineering.topology.application.service;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "hyflo.network.shared-map")
public class SharedCompanyMapProperties {

    private static final Pattern COMPANY_CODE = Pattern.compile("[A-Z][A-Z0-9_.-]{0,63}");
    private static final Pattern FEATURE_CODE =
            Pattern.compile("[A-Z][A-Z0-9_.-]*(?:/[A-Z0-9][A-Z0-9_.-]*)*");

    private Map<String, Approval> companies = Map.of();

    public Map<String, Approval> getCompanies() {
        return companies;
    }

    public void setCompanies(Map<String, Approval> companies) {
        if (companies.keySet().stream().anyMatch(code -> !COMPANY_CODE.matcher(code).matches())) {
            throw new IllegalArgumentException("Invalid shared map company code");
        }
        this.companies = Map.copyOf(companies);
    }

    public Optional<Approval> approval(String companyCode) {
        return Optional.ofNullable(companies.get(companyCode));
    }

    public record Approval(Set<String> pipelineCodes, Set<String> facilityCodes) {
        public Approval {
            pipelineCodes = verifiedCodes(pipelineCodes);
            facilityCodes = verifiedCodes(facilityCodes);
        }

        private static Set<String> verifiedCodes(Set<String> codes) {
            if (codes == null) return Set.of();
            if (codes.stream().anyMatch(code -> code == null || code.length() > 64
                    || !FEATURE_CODE.matcher(code).matches())) {
                throw new IllegalArgumentException("Invalid shared map feature code");
            }
            return Set.copyOf(codes);
        }
    }
}

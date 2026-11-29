/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AnalyticsRunRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Intelligence / Analytics
 * @Package     : dz.sh.hyflo.modules.intelligence.analytics.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned typed repository.
 */

package dz.sh.hyflo.modules.intelligence.analytics.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsRun;
import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface AnalyticsRunRepository extends Repository<AnalyticsRun, Long> {
    Optional<AnalyticsRun> findById(Long id);
}

/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AlarmRestrictionRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Safety / Alarm
 * @Package     : dz.sh.hyflo.modules.safety.alarm.infrastructure.persistence.repository
 *
 * @Description : Declares the owner repository for AlarmRestriction.
 */

package dz.sh.hyflo.modules.safety.alarm.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.safety.alarm.domain.model.AlarmRestriction;
import org.springframework.data.repository.Repository;

public interface AlarmRestrictionRepository extends Repository<AlarmRestriction, Long> {
}

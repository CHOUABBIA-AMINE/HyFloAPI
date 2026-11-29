/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AlarmLifecycleEventRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Safety / Alarm
 * @Package     : dz.sh.hyflo.modules.safety.alarm.infrastructure.persistence.repository
 *
 * @Description : Declares the owner repository for AlarmLifecycleEvent.
 */

package dz.sh.hyflo.modules.safety.alarm.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.safety.alarm.domain.model.AlarmLifecycleEvent;
import org.springframework.data.repository.Repository;

public interface AlarmLifecycleEventRepository extends Repository<AlarmLifecycleEvent, Long> {
}

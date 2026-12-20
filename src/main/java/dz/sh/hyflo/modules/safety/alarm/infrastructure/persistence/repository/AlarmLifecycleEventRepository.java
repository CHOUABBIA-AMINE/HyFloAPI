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
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface AlarmLifecycleEventRepository extends Repository<AlarmLifecycleEvent, Long> {
    AlarmLifecycleEvent save(AlarmLifecycleEvent event);
    java.util.Optional<AlarmLifecycleEvent> findByAlarmIdAndSequence(long alarmId,int sequence);
    @Query("""
            select event from AlarmLifecycleEvent event
            join fetch event.resultingStatusAlarmClassification
            where event.alarm.id in :alarmIds
              and event.sequence = (select max(previous.sequence) from AlarmLifecycleEvent previous
                                    where previous.alarm.id = event.alarm.id)
            """)
    List<AlarmLifecycleEvent> findLatestForAlarms(Collection<Long> alarmIds);

    @Query("select e from AlarmLifecycleEvent e join fetch e.resultingStatusAlarmClassification where e.alarm.id=:alarm order by e.sequence")
    List<AlarmLifecycleEvent> history(long alarm,org.springframework.data.domain.Pageable page);

}

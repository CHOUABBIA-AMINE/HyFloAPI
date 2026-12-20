/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AlarmRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Safety / Alarm
 * @Package     : dz.sh.hyflo.modules.safety.alarm.infrastructure.persistence.repository
 *
 * @Description : Declares the owner repository for Alarm.
 */

package dz.sh.hyflo.modules.safety.alarm.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.safety.alarm.domain.model.Alarm;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface AlarmRepository extends Repository<Alarm, Long> {
    @Query("""
            select alarm from Alarm alarm
            join fetch alarm.typeAlarmClassification
            join fetch alarm.severityAlarmClassification
            where alarm.subjectTypeCode = :subjectType and alarm.subjectId = :subjectId
              and alarm.ownerOrganizationUnitId in :owners and alarm.id > :after
            order by alarm.id
            """)
    List<Alarm> findRecordedSubjectPage(String subjectType, long subjectId, Set<Long> owners, long after, Pageable page);

    Alarm save(Alarm alarm);
    java.util.Optional<Alarm> findBySourceKindAndSourceEventKey(String kind,String key);
    boolean existsByOwnerOrganizationUnitId(long id);

    @Query("select a from Alarm a where a.ownerOrganizationUnitId=:company and a.monitoringAlertCandidateId=:candidate")
    List<Alarm> findScopedCandidate(long company,long candidate,Pageable page);
    @Query("select a from Alarm a where a.ownerOrganizationUnitId=:company and a.sourceKind='MONITORING' and a.sourceEventKey like 'R10.%' and a.id=:id")
    java.util.Optional<Alarm> findPersonalAlarm(long company,long id);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Alarm a where a.ownerOrganizationUnitId=:company and a.sourceKind='MONITORING' and a.sourceEventKey like 'R10.%' and a.id=:id")
    java.util.Optional<Alarm> lockPersonalAlarm(long company,long id);

}

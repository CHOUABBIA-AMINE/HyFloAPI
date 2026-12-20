/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AlarmClassificationRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Safety / Alarm
 * @Package     : dz.sh.hyflo.modules.safety.alarm.infrastructure.persistence.repository
 *
 * @Description : Declares the owner repository for AlarmClassification.
 */

package dz.sh.hyflo.modules.safety.alarm.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.safety.alarm.domain.model.AlarmClassification;
import org.springframework.data.repository.Repository;

public interface AlarmClassificationRepository extends Repository<AlarmClassification, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select c from AlarmClassification c where c.scopeCode=:scope and c.code=:code")
    java.util.Optional<AlarmClassification> lockCode(String scope,String code);
    java.util.Optional<AlarmClassification> findByScopeCodeAndCode(String scope,String code);
}

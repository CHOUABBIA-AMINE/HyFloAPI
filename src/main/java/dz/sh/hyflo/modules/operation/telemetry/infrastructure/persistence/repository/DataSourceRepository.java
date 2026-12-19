/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : DataSourceRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Telemetry
 * @Package     : dz.sh.hyflo.modules.operation.telemetry.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for DataSource.
 */

package dz.sh.hyflo.modules.operation.telemetry.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.telemetry.domain.model.DataSource;
import org.springframework.data.repository.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;

public interface DataSourceRepository extends Repository<DataSource, Long> {
    DataSource save(DataSource source);
    java.util.Optional<DataSource> findById(Long id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from DataSource s where s.id=:id and s.ownerOrganizationUnitId=:company")
    java.util.Optional<DataSource> lockOwned(long id, long company);
    @Query("select s from DataSource s where s.ownerOrganizationUnitId=:company and s.externalSystemId is null and s.active=true and s.readingSourceNature.code='MANUAL' and s.readingSourceNature.active=true and s.id>:after order by s.id")
    java.util.List<DataSource> manualSources(long company, long after, Pageable page);
}

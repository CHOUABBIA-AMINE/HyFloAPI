/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PositionRepository
 * @CreatedOn   : 11-25-2026
 * @UpdatedOn   : 11-25-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Foundation / Organization
 * @Package     : dz.sh.hyflo.modules.foundation.organization.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned persistence repository for Position.
 */

package dz.sh.hyflo.modules.foundation.organization.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.foundation.organization.domain.model.Position;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.repository.Repository;

public interface PositionRepository extends Repository<Position, Long> {

    Position save(Position position);
    Optional<Position> findById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Position p where p.id = :id")
    Optional<Position> lockById(long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Position p where p.id = :id and p.positionStatus.code = 'ACTIVE'")
    Optional<Position> lockActiveById(long id);

    @Query("""
        select p from Position p where p.id > :after and (:onlyActive = false or p.positionStatus.code = 'ACTIVE')
        and (lower(p.code) like :prefix escape '!' or lower(p.titleAr) like :prefix escape '!'
          or lower(p.titleFr) like :prefix escape '!' or lower(p.titleEn) like :prefix escape '!')
        order by p.id
        """)
    List<Position> managementPage(long after, String prefix, boolean onlyActive, Pageable page);
}

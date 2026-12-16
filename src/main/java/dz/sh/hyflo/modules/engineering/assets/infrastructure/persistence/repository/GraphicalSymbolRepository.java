/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : GraphicalSymbolRepository
 * @CreatedOn   : 12-16-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository
 *
 * @Description : Provides bounded catalog pages and locked graphical-symbol mutations.
 */

package dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.assets.domain.model.GraphicalSymbol;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface GraphicalSymbolRepository extends Repository<GraphicalSymbol, Long> {
    List<GraphicalSymbol> findByActiveTrueAndIdGreaterThanOrderByIdAsc(long afterId, Pageable page);
    List<GraphicalSymbol> findByIdGreaterThanOrderByIdAsc(long afterId, Pageable page);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from GraphicalSymbol s where s.id = :id")
    Optional<GraphicalSymbol> findForUpdate(long id);

    GraphicalSymbol saveAndFlush(GraphicalSymbol symbol);
    void flush();
}

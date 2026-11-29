/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : CustodyQuantityCalculationRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Custody
 * @Package     : dz.sh.hyflo.modules.operation.custody.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for CustodyQuantityCalculation.
 */

package dz.sh.hyflo.modules.operation.custody.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyQuantityCalculation;
import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface CustodyQuantityCalculationRepository extends Repository<CustodyQuantityCalculation, Long> {
    Optional<CustodyQuantityCalculation> findById(Long id);
}

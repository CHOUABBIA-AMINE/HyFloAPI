/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : CustodyAgreementRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Custody
 * @Package     : dz.sh.hyflo.modules.operation.custody.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for CustodyAgreement.
 */

package dz.sh.hyflo.modules.operation.custody.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyAgreement;
import org.springframework.data.repository.Repository;

public interface CustodyAgreementRepository extends Repository<CustodyAgreement, Long> {
}

/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : DocumentTargetLinkRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Documents
 * @Package     : dz.sh.hyflo.modules.operation.documents.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for DocumentTargetLink.
 */

package dz.sh.hyflo.modules.operation.documents.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.documents.domain.model.DocumentTargetLink;
import org.springframework.data.repository.Repository;

public interface DocumentTargetLinkRepository extends Repository<DocumentTargetLink, Long> {
}

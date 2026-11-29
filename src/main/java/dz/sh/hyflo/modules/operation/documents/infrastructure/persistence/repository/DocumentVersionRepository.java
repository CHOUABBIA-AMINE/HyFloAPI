/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : DocumentVersionRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Documents
 * @Package     : dz.sh.hyflo.modules.operation.documents.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for DocumentVersion.
 */

package dz.sh.hyflo.modules.operation.documents.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.documents.domain.model.DocumentVersion;
import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface DocumentVersionRepository extends Repository<DocumentVersion, Long> {
    Optional<DocumentVersion> findById(Long id);
}

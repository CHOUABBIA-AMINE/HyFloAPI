/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : EquipmentRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for Equipment.
 */

package dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.assets.domain.model.Equipment;
import org.springframework.data.repository.Repository;

public interface EquipmentRepository extends Repository<Equipment, Long> {
    boolean existsById(Long id);

    java.util.Optional<Equipment> findById(Long id);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select t from Equipment t where t.id = :id")
    java.util.Optional<Equipment> lockForEquipment(long id);
    Equipment save(Equipment row);
    @org.springframework.data.jpa.repository.Query("""
            select x from Equipment x where x.ownerOrganizationUnitId in :owners and x.id > :cursor
            and (lower(x.code) like :prefix escape '!' or lower(x.name) like :prefix escape '!') order by x.id
            """)
    java.util.List<Equipment> directory(java.util.Set<Long> owners, long cursor, String prefix, org.springframework.data.domain.Pageable page);

    boolean existsByOwnerOrganizationUnitId(long id);
}

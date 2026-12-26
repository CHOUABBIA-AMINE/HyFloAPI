/**
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 * @Name        : EquipmentPortRepository
 * @CreatedOn   : 12-26-2026
 * @UpdatedOn   : 12-26-2026
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository
 * @Description : Declares equipment-scoped persistence operations for immutable ports.
 */
package dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.assets.domain.model.EquipmentPort;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

public interface EquipmentPortRepository extends Repository<EquipmentPort, Long> {

    EquipmentPort save(EquipmentPort port);

    boolean existsByEquipmentIdAndCode(long equipmentId, String code);

    Optional<EquipmentPort> findByIdAndEquipmentId(long id, long equipmentId);

    List<EquipmentPort> findByEquipmentIdAndIdGreaterThanOrderById(
            long equipmentId, long afterId, Pageable page);

    // Complete catalog, including unconnected ports. Call after locking the owning Equipment.
    List<EquipmentPort> findByEquipmentIdOrderById(long equipmentId);
}

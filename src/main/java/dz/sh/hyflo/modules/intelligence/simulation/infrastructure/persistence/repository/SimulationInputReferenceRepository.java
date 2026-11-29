/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : SimulationInputReferenceRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Intelligence / Simulation
 * @Package     : dz.sh.hyflo.modules.intelligence.simulation.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned typed repository.
 */

package dz.sh.hyflo.modules.intelligence.simulation.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationInputReference;
import java.util.List;
import org.springframework.data.repository.Repository;

public interface SimulationInputReferenceRepository extends Repository<SimulationInputReference, Long> {
    List<SimulationInputReference> findBySimulationInputSnapshot_IdOrderBySequence(Long id);
}

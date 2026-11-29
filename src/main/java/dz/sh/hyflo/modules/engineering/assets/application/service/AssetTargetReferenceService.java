/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AssetTargetReferenceService
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.application.service
 *
 * @Description : Resolves a typed Engineering target within its owning module.
 */

package dz.sh.hyflo.modules.engineering.assets.application.service;

import dz.sh.hyflo.modules.engineering.topology.contract.EngineeringTargetKind;
import dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository.FacilityRepository;
import dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository.EquipmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssetTargetReferenceService {
    private static final String INVALID_TARGET = "Invalid Engineering target reference";

    private final FacilityRepository facilitys;
    private final EquipmentRepository equipments;

    public AssetTargetReferenceService(FacilityRepository facilitys,
            EquipmentRepository equipments) {
        this.facilitys = facilitys;
        this.equipments = equipments;
    }

    /** Validates target identity for an already-authorized caller. */
    @Transactional(readOnly = true)
    public void requireExistingTarget(String kind, long targetId) {
        if (targetId <= 0 || !EngineeringTargetKind.supports(kind) || EngineeringTargetKind.isTopology(kind)) {
            throw new IllegalArgumentException(INVALID_TARGET);
        }
        boolean exists = switch (kind) {
            case "FACILITY" -> facilitys.existsById(targetId);
            case "EQUIPMENT" -> equipments.existsById(targetId);
            default -> false;
        };
        if (!exists) {
            throw new IllegalArgumentException(INVALID_TARGET);
        }
    }
}

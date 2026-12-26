/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityPhysicalConfigurationMapper
 * @CreatedOn   : 26-12-2026
 * @UpdatedOn   : 26-12-2026
 *
 * @Type        : Class
 * @Layer       : API
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.api.mapper
 *
 * @Description : Maps physical configuration commands and immutable snapshots.
 */

package dz.sh.hyflo.modules.engineering.assets.api.mapper;

import dz.sh.hyflo.modules.engineering.assets.api.request.FacilityPhysicalConfigurationRequests;
import dz.sh.hyflo.modules.engineering.assets.api.response.FacilityPhysicalConfigurationResponses;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityPhysicalConfigurationService;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public final class FacilityPhysicalConfigurationMapper {
    private FacilityPhysicalConfigurationMapper() {}

    public static long id(String value) { return EquipmentManagementMapper.id(value); }
    public static long cursor(String value) { return EquipmentManagementMapper.cursor(value); }
    private static String text(Long value) { return value == null ? null : value.toString(); }

    public static FacilityPhysicalConfigurationService.Replacement command(
            FacilityPhysicalConfigurationRequests.Replacement r) {
        return new FacilityPhysicalConfigurationService.Replacement(
                cursor(r.expectedVersion()), r.reason(),
                r.installationIds().stream().map(FacilityPhysicalConfigurationMapper::id).toList(),
                r.hydraulic().stream().map(h -> new FacilityPhysicalConfigurationService.Hydraulic(
                        command(h.source()), command(h.target()))).toList(),
                r.mechanical().stream().map(m -> new FacilityPhysicalConfigurationService.Mechanical(
                        id(m.driverInstallationId()), id(m.drivenInstallationId()))).toList());
    }

    private static FacilityPhysicalConfigurationService.Endpoint command(
            FacilityPhysicalConfigurationRequests.Endpoint e) {
        return new FacilityPhysicalConfigurationService.Endpoint(id(e.installationId()), id(e.portId()));
    }

    private static FacilityPhysicalConfigurationResponses.Endpoint response(
            FacilityPhysicalConfigurationService.Endpoint e) {
        return new FacilityPhysicalConfigurationResponses.Endpoint(text(e.installationId()), text(e.portId()));
    }

    private static List<FacilityPhysicalConfigurationResponses.Port> ports(String snapshot) {
        if (snapshot == null || snapshot.length() > 16000) throw invalidSnapshot();
        String[] lines = snapshot.split("\\n", -1);
        if (!"v1".equals(lines[0])) throw invalidSnapshot();
        var result = new ArrayList<FacilityPhysicalConfigurationResponses.Port>();
        var codes = new HashSet<String>();
        long previous = 0;
        for (int i = 1; i < lines.length; i++) {
            String[] fields = lines[i].split("\\|", -1);
            if (fields.length != 5) throw invalidSnapshot();
            long portId;
            try { portId = id(fields[0]); }
            catch (IllegalArgumentException ex) { throw invalidSnapshot(); }
            if (portId <= previous || !fields[1].matches("[A-Z][A-Z0-9_.-]{0,63}")
                    || !codes.add(fields[1]) || !fields[2].matches("INLET|OUTLET")
                    || !fields[3].matches("[A-Z][A-Z0-9_.-]{0,63}")
                    || !fields[4].matches("0|1")) throw invalidSnapshot();
            result.add(new FacilityPhysicalConfigurationResponses.Port(text(portId), fields[1],
                    fields[2], fields[3], "1".equals(fields[4])));
            previous = portId;
        }
        return List.copyOf(result);
    }

    private static IllegalStateException invalidSnapshot() {
        return new IllegalStateException("Invalid stored configuration port snapshot");
    }

    public static FacilityPhysicalConfigurationResponses.Snapshot response(
            FacilityPhysicalConfigurationService.Snapshot s) {
        var g = s.graph();
        var graph = new FacilityPhysicalConfigurationResponses.Graph(
                g.members().stream().map(m -> new FacilityPhysicalConfigurationResponses.Member(
                        text(m.installationId()), text(m.equipmentId()), ports(m.portSnapshot()))).toList(),
                g.hydraulic().stream().map(h -> new FacilityPhysicalConfigurationResponses.Hydraulic(
                        response(h.source()), response(h.target()))).toList(),
                g.mechanical().stream().map(m -> new FacilityPhysicalConfigurationResponses.Mechanical(
                        text(m.driverInstallationId()), text(m.drivenInstallationId()))).toList());
        return new FacilityPhysicalConfigurationResponses.Snapshot(text(s.facilityId()), text(s.version()),
                text(s.revisionId()), text(s.revisionNumber()), s.completeness(), s.reason(),
                s.createdAt(), s.effectiveDate(), text(s.actorId()), graph);
    }

    public static FacilityPhysicalConfigurationResponses.Page response(
            FacilityPhysicalConfigurationService.Page page) {
        return new FacilityPhysicalConfigurationResponses.Page(
                page.items().stream().map(FacilityPhysicalConfigurationMapper::response).toList(),
                text(page.nextAfterId()));
    }
}

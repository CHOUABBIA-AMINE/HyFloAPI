package dz.sh.hyflo;

import static org.junit.jupiter.api.Assertions.*;
import dz.sh.hyflo.modules.engineering.topology.api.mapper.TopologyManagementMapper;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyManagementService;
import java.util.List;
import org.junit.jupiter.api.Test;

class FacilitySystemMembershipMappingTest {
    @Test
    void preservesExactIdentifiersAndTopologyOwnedVersionInFacilityIndex() {
        var facilityId = 9007199254740993L;
        var systemId = 9007199254740994L;
        var row = new TopologyManagementService.FacilitySystemEntry(
                facilityId, 9007199254740995L, systemId, 42L, false,
                new TopologyManagementService.Reference(systemId, "GZ2", "System GZ2", true));
        var page = new TopologyManagementService.FacilitySystemPage(facilityId, List.of(row), row.associationId());
        var response = TopologyManagementMapper.response(page);

        assertEquals("9007199254740993", response.facilityId());
        assertEquals("9007199254740995", response.nextAfterId());
        assertEquals(1, response.items().size());
        var mapped = response.items().get(0);
        assertEquals("9007199254740994", mapped.systemId());
        assertEquals("9007199254740995", mapped.associationId());
        assertEquals("42", mapped.version());
        assertFalse(mapped.revisionBlocked());
        assertEquals(mapped.systemId(), mapped.system().id());
        assertEquals("GZ2", mapped.system().code());
    }
}

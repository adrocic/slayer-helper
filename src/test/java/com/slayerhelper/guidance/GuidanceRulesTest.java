package com.slayerhelper.guidance;

import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class GuidanceRulesTest {
    @Test
    public void unknownTaskHasNoGuessedWaypoints() {
        assertTrue(GuidanceCatalog.forTask("unrecognized assignment").isEmpty());
    }

    @Test
    public void sailingQuestAndTaskOnlyGate() {
        GuidanceLocation east = GuidanceCatalog.forTask("Gryphons").stream()
            .filter(GuidanceLocation::isTaskOnly).findFirst().orElseThrow();
        assertFalse(GuidanceRules.blockers(east, true, 60, 51, 44, false, false, false, "").isEmpty());
        assertTrue(GuidanceRules.blockers(east, true, 60, 51, 45, true, true, false, "").isEmpty());
    }

    @Test
    public void areaLockedAssignmentFailsClosed() {
        GuidanceLocation tower = GuidanceCatalog.forTask("Bloodvelds").get(0);
        assertFalse(GuidanceRules.blockers(tower, true, 60, 50, 1, true, true, true, "Unknown area").isEmpty());
        assertTrue(GuidanceRules.blockers(tower, true, 60, 50, 1, true, true, true, "Slayer Tower").isEmpty());
    }

    @Test
    public void gearAlternativesAreOrNotAnd() {
        GearRequirement req = new GearRequirement("Boots", Set.of(1, 2, 3));
        assertTrue(req.satisfiedBy(Set.of(2)));
        assertFalse(req.satisfiedBy(Set.of(4)));
    }

    @Test
    public void cannonFilterDoesNotTreatUnknownAsAllowed() {
        GuidanceLocation tower = GuidanceCatalog.forTask("Bloodvelds").get(0);
        assertEquals(GuidanceCatalog.CannonStatus.PROHIBITED, GuidanceCatalog.cannonStatus(tower));
        GuidanceLocation chasm = GuidanceCatalog.forTask("Greater demons").stream()
            .filter(location -> location.getName().equals("Chasm of Fire")).findFirst().orElseThrow();
        assertEquals(GuidanceCatalog.CannonStatus.ALLOWED, GuidanceCatalog.cannonStatus(chasm));
        assertFalse(chasm.isTaskOnly());
        GuidanceLocation fremennik = GuidanceCatalog.forTask("Basilisks").get(0);
        assertEquals(GuidanceCatalog.CannonStatus.UNKNOWN, GuidanceCatalog.cannonStatus(fremennik));
    }

    @Test
    public void heatProtectionRespectsDiaryExemption() {
        assertEquals(1, GuidanceRules.gear("wyrms", true, false).size());
        assertTrue(GuidanceRules.gear("wyrms", true, true).isEmpty());
    }
}

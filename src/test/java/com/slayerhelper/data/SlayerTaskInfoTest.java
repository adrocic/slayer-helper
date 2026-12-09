package com.slayerhelper.data;

import org.junit.Test;
import static org.junit.Assert.*;

public class SlayerTaskInfoTest {
    @Test
    public void cacheOnlyTaskCanBeDisplayed() {
        SlayerTaskInfo info = new SlayerTaskInfo(123, "New task", 0);
        assertFalse(info.hasJsonData());
        assertNotNull(info.toSlayerTask());
        assertEquals("New task", info.toSlayerTask().getMonster());
        assertEquals(0, info.toSlayerTask().getLocations().length);
    }

    @Test
    public void kuradalSharesDuradelAssignments() {
        assertTrue(SlayerMaster.fromId(5).contains(SlayerMaster.DURADEL));
        assertTrue(SlayerMaster.fromId(5).contains(SlayerMaster.KURADAL));
    }
}

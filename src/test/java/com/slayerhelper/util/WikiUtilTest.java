package com.slayerhelper.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class WikiUtilTest {
    @Test
    public void preservesMultiWordPages() {
        assertEquals("https://oldschool.runescape.wiki/w/Ancient_Cavern",
            WikiUtil.getWikiUrl("Map Location", "Ancient Cavern"));
        assertEquals("https://oldschool.runescape.wiki/w/Boots_of_stone",
            WikiUtil.getWikiUrl("Items Needed", "Boots of stone"));
    }

    @Test
    public void noLinkForNone() {
        assertNull(WikiUtil.getWikiUrl("Items Needed", "None"));
        assertFalse(WikiUtil.createLinkButton("None", null).isEnabled());
    }
}

package com.slayerhelper.guidance;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.Value;
import net.runelite.api.Quest;
import net.runelite.api.coords.WorldPoint;

/** A public travel waypoint, not a combat tile or an automatic game action. */
@Value
public class GuidanceLocation {
    String name;
    WorldPoint waypoint;
    Set<String> tasks;
    Quest quest;
    int sailingLevel;
    boolean taskOnly;
    boolean heatProtection;
    String travelNote;

    public boolean supports(String taskName) {
        return tasks.contains(normalize(taskName));
    }

    public static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9 ]", "").replaceAll("\\s+", " ");
    }
}

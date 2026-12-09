package com.slayerhelper.guidance;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.runelite.api.Quest;
import net.runelite.api.coords.WorldPoint;

/** Curated seed catalog; unsupported locations are never advertised as accessible. */
public final class GuidanceCatalog {
    private GuidanceCatalog() {
    }

    private static final List<GuidanceLocation> LOCATIONS = List.of(
        new GuidanceLocation("Slayer Tower", new WorldPoint(3421, 3537, 0),
            Set.of("aberrant spectres", "aberrant spectre", "banshees", "banshee",
                "bloodvelds", "bloodveld", "infernal mages", "infernal mage", "crawling hands",
                "crawling hand", "gargoyles", "gargoyle", "nechryael", "abyssal demons", "abyssal demon"),
            Quest.PRIEST_IN_PERIL, 0, false, false, "Slayer ring arrival; continue to the correct floor."),
        new GuidanceLocation("Catacombs of Kourend", new WorldPoint(1639, 3673, 0),
            Set.of("abyssal demons", "abyssal demon", "black demons", "black demon",
                "greater demons", "greater demon", "dagannoths", "dagannoth",
                "bloodvelds", "bloodveld", "jellies", "jelly", "nechryael",
                "aberrant spectres", "aberrant spectre", "dust devils", "dust devil"),
            null, 0, false, false, "Main statue entrance; find the appropriate dungeon section."),
        new GuidanceLocation("Karuulm Slayer Dungeon", new WorldPoint(1310, 3796, 0),
            Set.of("wyrms", "wyrm", "drakes", "drake", "hydras", "hydra",
                "hellhounds", "hellhound", "sulphur lizards", "sulphur lizard"),
            null, 0, false, true, "Mount Karuulm arrival point; descend into the dungeon. Some chambers are task-only."),
        new GuidanceLocation("Forthos Dungeon", new WorldPoint(1670, 3569, 0),
            Set.of("temple spiders", "temple spider", "undead druids", "undead druid"),
            null, 0, false, false, "Surface staircase; continue to the relevant monsters."),
        new GuidanceLocation("Great Conch - western gryphon cave", new WorldPoint(3122, 2490, 0),
            Set.of("gryphons", "gryphon"), Quest.TROUBLED_TORTUGANS, 45, false, false,
            "Western cave entrance; charter, ferry or sail using unlocked travel options."),
        new GuidanceLocation("Great Conch - eastern gryphon cave", new WorldPoint(3234, 2418, 0),
            Set.of("gryphons", "gryphon"), Quest.TROUBLED_TORTUGANS, 45, true, false,
            "Task-only cave entrance; an active gryphon assignment is required."),
        new GuidanceLocation("Fremennik Slayer Dungeon", new WorldPoint(2796, 3616, 0),
            Set.of("cave crawlers", "cave crawler", "rockslugs", "rockslug", "cockatrice", "cockatrices",
                "pyrefiends", "pyrefiend", "basilisks", "basilisk", "jellies", "jelly", "turoth", "turoths",
                "kurask", "kurasks"), null, 0, false, false,
            "Main cave entrance. Some branches have additional requirements."),
        new GuidanceLocation("Taverley Dungeon", new WorldPoint(2884, 3398, 0),
            Set.of("lesser demons", "lesser demon", "black demons", "black demon",
                "hellhounds", "hellhound", "blue dragons", "blue dragon", "black dragons", "black dragon",
                "chaos druids", "chaos druid"), null, 0, false, false,
            "Surface ladder; deeper areas can require a dusty key or Agility shortcut. Route to entrance only."),
        new GuidanceLocation("Chasm of Fire", new WorldPoint(1435, 3671, 0),
            Set.of("lesser demons", "lesser demon", "greater demons", "greater demon",
                "black demons", "black demon"), null, 0, false, false,
            "Entrance to demon areas; choose the appropriate floor."),
        new GuidanceLocation("Wyrmscraig Cavern", new WorldPoint(2530, 2205, 0),
            Set.of("wyrms", "wyrm"), Quest.FALLEN_FROM_GRACE, 62, false, false,
            "Cavern approach; conservative full-quest requirement. Check boat size and cave access.")
    );

    public enum CannonStatus {
        ALLOWED("Allowed in documented area"), PROHIBITED("Not allowed"), UNKNOWN("Not verified");

        private final String label;

        CannonStatus(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    // Unknown is intentionally not interpreted as allowed. Dungeon-wide
    // labels are limited to places whose rules have been independently checked.
    public static CannonStatus cannonStatus(GuidanceLocation location) {
        switch (location.getName()) {
            case "Chasm of Fire":
            case "Wyrmscraig Cavern":
                return CannonStatus.ALLOWED;
            case "Slayer Tower":
            case "Catacombs of Kourend":
            case "Forthos Dungeon":
            case "Karuulm Slayer Dungeon":
                return CannonStatus.PROHIBITED;
            default:
                return CannonStatus.UNKNOWN;
        }
    }

    public static List<GuidanceLocation> forTask(String task) {
        return LOCATIONS.stream().filter(location -> location.supports(task)).collect(Collectors.toList());
    }
}

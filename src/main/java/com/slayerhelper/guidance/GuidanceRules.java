package com.slayerhelper.guidance;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.runelite.api.gameval.ItemID;
import net.runelite.client.game.ItemVariationMapping;

/** Pure eligibility helpers and explicitly curated equipment alternatives. */
public final class GuidanceRules {
    private GuidanceRules() {
    }

    public static boolean areaMatches(String assignedArea, String location) {
        return GuidanceLocation.normalize(assignedArea).equals(GuidanceLocation.normalize(location));
    }

    public static List<String> blockers(GuidanceLocation location, boolean members, int slayerLevel,
                                        int requiredSlayer, int sailingLevel, boolean questComplete,
                                        boolean matchingAssignment, boolean restrictedArea,
                                        String assignedArea) {
        List<String> result = new ArrayList<>();
        if (!members) {
            result.add("Members world required");
        }
        if (slayerLevel < requiredSlayer) {
            result.add("Slayer " + requiredSlayer);
        }
        if (sailingLevel < location.getSailingLevel()) {
            result.add("Sailing " + location.getSailingLevel());
        }
        if (location.getQuest() != null && !questComplete) {
            result.add("Complete " + location.getQuest().getName());
        }
        if (location.isTaskOnly() && !matchingAssignment) {
            result.add("Matching active assignment required");
        }
        if (restrictedArea && !areaMatches(assignedArea, location.getName())) {
            result.add("Assignment area: " + assignedArea + " (location not verified for this area)");
        }
        return result;
    }

    private static Set<Integer> alternatives(Integer... ids) {
        return Stream.of(ids).flatMap(id -> Stream.concat(Stream.of(id),
            ItemVariationMapping.getVariations(ItemVariationMapping.map(id)).stream())).collect(Collectors.toSet());
    }

    public static List<GearRequirement> gear(String task, boolean heatProtection, boolean heatExempt) {
        List<GearRequirement> result = new ArrayList<>();
        String name = GuidanceLocation.normalize(task);
        if (heatProtection && !heatExempt) {
            result.add(new GearRequirement("Heat protection boots (wear before entering hot areas)",
                Set.of(ItemID.BOOTS_OF_STONE, ItemID.BOOTS_OF_BRIMSTONE, ItemID.GRANITE_BOOTS)));
        }
        if (Set.of("aberrant spectre", "aberrant spectres").contains(name)) {
            result.add(new GearRequirement("Nose peg or Slayer helmet",
                alternatives(ItemID.SLAYER_NOSEPEG, ItemID.SLAYER_HELM, ItemID.SLAYER_HELM_I)));
        }
        if (Set.of("banshee", "banshees").contains(name)) {
            result.add(new GearRequirement("Earmuffs or Slayer helmet",
                alternatives(ItemID.SLAYER_EARMUFFS, ItemID.SLAYER_HELM, ItemID.SLAYER_HELM_I)));
        }
        if (Set.of("gargoyle", "gargoyles").contains(name)) {
            result.add(new GearRequirement("Rock hammer or rock thrownhammer",
                Set.of(ItemID.SLAYER_ROCK_HAMMER, ItemID.SLAYER_ROCK_THROWNHAMMER)));
        }
        if (Set.of("dust devil", "dust devils").contains(name)) {
            result.add(new GearRequirement("Facemask or Slayer helmet",
                alternatives(ItemID.SLAYER_FACEMASK, ItemID.SLAYER_HELM, ItemID.SLAYER_HELM_I)));
        }
        if (Set.of("cockatrice", "cockatrices", "basilisk", "basilisks").contains(name)) {
            result.add(new GearRequirement("Mirror shield or V's shield (equip)",
                Set.of(ItemID.SLAYER_MIRROR_SHIELD, ItemID.VIKINGEXILE_V_SHIELD)));
        }
        if (Set.of("rockslug", "rockslugs").contains(name)) {
            result.add(new GearRequirement("Bag of salt (finisher)", Set.of(ItemID.SLAYER_BAG_OF_SALT)));
        }
        if (Set.of("cave horror", "cave horrors").contains(name)) {
            result.add(new GearRequirement("Witchwood icon or Slayer helmet (equip)",
                alternatives(ItemID.WITCHWOOD_ICON, ItemID.SLAYER_HELM, ItemID.SLAYER_HELM_I)));
        }
        if (Set.of("wall beast", "wall beasts").contains(name)) {
            result.add(new GearRequirement("Spiny helmet or Slayer helmet (equip)",
                alternatives(ItemID.WALLBEAST_SPIKE_HELMET, ItemID.SLAYER_HELM, ItemID.SLAYER_HELM_I)));
        }
        if (Set.of("harpie bug swarm", "harpie bug swarms").contains(name)) {
            result.add(new GearRequirement("Lit bug lantern (equip)", Set.of(ItemID.SLAYER_BUGLAN_ON)));
        }
        if (Set.of("killerwatt", "killerwatts").contains(name)) {
            result.add(new GearRequirement("Insulated boots (equip)", Set.of(ItemID.SLAYER_BOOTS)));
        }
        return result;
    }
}

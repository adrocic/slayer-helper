package com.slayerhelper.domain;

import net.runelite.api.gameval.ItemID;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum SlayerRequiredItem {
	NOSE_PEG(ItemID.SLAYER_NOSEPEG, "Nose peg"),
	EARMUFFS(ItemID.SLAYER_EARMUFFS, "Earmuffs"),
	SLAYER_HELMET(ItemID.SLAYER_HELM, "Slayer helmet"),
	MIRROR_SHIELD(ItemID.SLAYER_MIRROR_SHIELD, "Mirror shield"),
	VS_SHIELD(ItemID.VIKINGEXILE_V_SHIELD, "V's shield"),
	FACEMASK(ItemID.SLAYER_FACEMASK, "Facemask"),
	ROCK_HAMMER(ItemID.SLAYER_ROCK_HAMMER, "Rock hammer"),
	ROCK_THROWNHAMMER(ItemID.SLAYER_ROCK_THROWNHAMMER, "Rock thrownhammer"),
	SPINY_HELMET(ItemID.WALLBEAST_SPIKE_HELMET, "Spiny helmet"),
	WITCHWOOD_ICON(ItemID.WITCHWOOD_ICON, "Witchwood icon"),
	BULLSEYE_LANTERN(ItemID.BULLSEYE_LANTERN_LIT, "Bullseye lantern (lit)"),
	LIT_BUG_LANTERN(ItemID.SLAYER_BUGLAN_ON, "Lit bug lantern"),
	BOOTS_OF_STONE(ItemID.BOOTS_OF_STONE, "Boots of stone"),
	BOOTS_OF_BRIMSTONE(ItemID.BOOTS_OF_BRIMSTONE, "Boots of brimstone"),
	GRANITE_BOOTS(ItemID.GRANITE_BOOTS, "Granite boots"),
	INSULATED_BOOTS(ItemID.SLAYER_BOOTS, "Insulated boots"),
	ELEMENTAL_SHIELD(ItemID.ELEMENTAL_SHIELD, "Elemental shield"),
	MIND_SHIELD(ItemID.ELEMENTAL_MIND_SHIELD, "Mind shield"),
	ANCIENT_WYVERN_SHIELD(ItemID.WYVERN_SHIELD, "Ancient wyvern shield"),
	DRAGONFIRE_SHIELD(ItemID.DRAGONFIRE_SHIELD, "Dragonfire shield"),
	ANTIDRAGON_SHIELD(ItemID.ANTIDRAGONBREATHSHIELD, "Anti-dragon shield"),
	SLAYER_GLOVES(ItemID.SLAYERGUIDE_SLAYER_GLOVES, "Slayer gloves");

	private final int itemId;
	private final String displayName;

	SlayerRequiredItem(int itemId, String displayName) {
		this.itemId = itemId;
		this.displayName = displayName;
	}

	public int getItemId() {
		return itemId;
	}

	public String getDisplayName() {
		return displayName;
	}

	private static final Map<String, SlayerRequiredItem> BY_DISPLAY_NAME = Arrays.stream(values())
		.collect(Collectors.toMap(s -> s.displayName.toLowerCase().trim(), Function.identity(), (a, b) -> a));

	public static SlayerRequiredItem fromDisplayName(String displayName) {
		if (displayName == null || displayName.isBlank()) {
			return null;
		}
		return BY_DISPLAY_NAME.get(displayName.toLowerCase().trim());
	}
}

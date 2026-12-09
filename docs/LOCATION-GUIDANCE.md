# Slayer location guidance (initial feature implementation)

## Architecture and compliance

- Native RuneLite WorldMapPointManager markers and WorldMap.setWorldMapPositionTarget provide a standalone map waypoint.
- Optional Shortest Path PluginMessage query/result, then path, using public JDK/RuneLite types only. The route may include a bank detour for curated gear requirements. No dependency on another plugin's Java classes, no config overrides and no automatic game actions.
- All client reads and routing requests occur on ClientThread. Swing updates occur on the EDT. Only our own map marker is removed; external paths remain under the player's control.
- Explicit player action only; no combat overlays or prayer recommendations.

## Initial coverage

Slayer Tower, Catacombs, Mount Karuulm arrival, Forthos Dungeon, western/eastern Great Conch gryphon cave approaches, and Wyrmscraig Cavern approach. These are travel waypoints, not verified monster spawn tiles. Only explicitly curated task names are supported. Unverified tasks/locations have no waypoint. Area-locked assignments are conservative: unmatched names are blocked rather than guessed.

The gear checker reads carried/equipped items and uses alternative groups. The Kourend elite reward flag is checked for heat protection. Slayer helmet variations are accepted via RuneLite item variation mapping. Unknown equipment and route unlocks are not assumed satisfied.

## Sources

- https://github.com/Skretzo/shortest-path/blob/master/docs/Cross-plugin-communication.md (query/path contract and gear-aware bank detours)
- https://github.com/Skretzo/shortest-path/blob/master/src/main/resources/transports/transports.tsv (individual entrance coordinates)
- https://github.com/Skretzo/shortest-path/blob/master/src/main/resources/transports/teleportation_items.tsv (Slayer Tower and Karuulm arrival coordinates)
- https://oldschool.runescape.wiki/w/Slayer_Tower
- https://oldschool.runescape.wiki/w/Karuulm_Slayer_Dungeon
- https://oldschool.runescape.wiki/w/Slayer_task/Gryphons
- https://oldschool.runescape.wiki/w/Slayer_task/Wyrms
- https://oldschool.runescape.wiki/w/Wyrmscraig_Cavern

Only individual factual coordinates and requirements are used; the source project data is not redistributed wholesale.

## Required before release

Compile and run tests on the maintenance base. Test in-game with and without Shortest Path, on locked/unlocked quests, insufficient Sailing, restricted Slayer areas, carried vs worn vs absent gear, diary exemptions, world hopping and plugin toggling. Verify each waypoint in-game and expand the catalog to all current tasks (including Aquanites and Frost dragons), per-location monster eligibility, more quest/diary/skill gates and Sailing transport/boat restrictions. The current full-quest gates are intentionally conservative. Check route query support against the installed Shortest Path release; if no response, use the native waypoint instead. Verify gear variants, consumable quantities, and task-specific gear. No complete accessibility or combat readiness claim is made.

Generated-by: ChatGPT

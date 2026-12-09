# Preparation release checkpoint

The combined feature branch remains the only feature PR. Navigation uses the published Shortest Path multi-target query API to choose among eligible documented entrance waypoints, including item alternatives and possible bank detours. Results with unknown equipment are not automatically drawn; a response must identify a known candidate before a path is requested. The player explicitly initiates navigation.

Additional documented entrances: Fremennik Slayer Dungeon, Taverley Dungeon, Chasm of Fire. These are entrance waypoints, not exact monster targets. Taverley interior access is NOT certified by reaching its entrance. Dungeon-specific restrictions and route endpoints need in-game review.

Verified facts used in the correction pass:
- https://oldschool.runescape.wiki/w/Slayer_task/Wyrms
- https://oldschool.runescape.wiki/w/Slayer_task/Aquanites
- https://oldschool.runescape.wiki/w/Gryphon
- https://oldschool.runescape.wiki/w/Frost_dragon/Strategies
- https://github.com/Skretzo/shortest-path/blob/master/docs/Cross-plugin-communication.md
- https://github.com/Skretzo/shortest-path/blob/master/src/main/resources/transports/transports.tsv

Aquanite access requires 73 Sailing and an adamant-or-better keel; Frost dragons require 87 Sailing. Do not add navigable destinations until coordinates, boat restrictions and access are verified. Wyrm footwear depends on location, not the assignment itself. Current gear checker is partial; it does not certify combat readiness.

A profile-scoped favorite per task, cannon filtering for verified dungeon-wide rules, query timeout and assignment-change recheck have been added. Chasm of Fire no longer requires an assignment; ordinary hydras do not require one either (Alchemical Hydra does). Cannon rules: https://oldschool.runescape.wiki/w/Chasm_of_Fire, https://oldschool.runescape.wiki/w/Slayer_Tower, https://oldschool.runescape.wiki/w/Forthos_Dungeon, https://oldschool.runescape.wiki/w/Wyrm.

Remaining: full location catalog and individual spawn-area validation, complete equipment rules including optional unlocks and recommended supplies, static combat-stat references, full cannon/multicombat coverage, resource loading off the client thread, compilation and user in-game verification. No analytics, loot tracking or custom pathfinding.

Generated-by: ChatGPT

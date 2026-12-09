# Two-PR release plan

1. Merge chore/runelite-modernization into master (build, compliance and foundational fixes).
2. Merge feature/slayer-location-guidance into master after PR 1 (includes fix/slayer-data-and-wiki commits, guidance, preparation and UI). If PR 1 is squash-merged, rebase or reconcile its changes before reviewing PR 2. Do not open a separate maintenance PR.

The search-first sidebar preserves existing art, colors and reference sections. Travel contains native map/optional route guidance and legacy location names; Gear contains the existing item reference; Info contains attacks, attributes, masters, variants and Wiki links. The active-assignment button opens a cache-resolved assignment; new assignments open automatically only when the user is browsing without an active search. Navigation always requires a click. Account data is not transmitted.

## Scope
Include complete verified Slayer content, location access rules, navigation, equipment alternatives, current assignment, and relevant monster reference details. Keep favorites, fastest-route selection and optional gear within this same release branch if implemented before review. No separate analytics, loot tracking, XP tracking, custom pathfinder, kill-counter overlay, combat tile guidance, or non-Slayer catalog. Do not duplicate core RuneLite tracking.

## Validation outstanding
Compile and run Gradle tests, manually check sidebar layout at standard and scaled UI sizes, browse/search/clear, new task and boss assignment detection, log in/out, and gear/location/navigation checks. Verify all task data and route requirements before release. Full location coverage, route ranking, optional equipment, cannon data, favorites, combat statistics/weaknesses and thread-safe resource loading still need work; this commit does not claim those features are complete.

Generated-by: ChatGPT

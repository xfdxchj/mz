# Community Craftmine patch port — NeoForge

Source project: https://github.com/zly2006/25w14craftmine-Bug-Fixes
Target: `source/craftminefixes` (NeoForge 25w14craftmine).

## Ported fixes

The following fixes have been adapted into the NeoForge module and registered in `craftminefixes.mixins.json`:

1. `CommunityMineCraftingMenuMixin` — blocks THROW clicks in MineCraftingMenu.
2. `CommunityServerPlayerTickMixin` — processes completed mines during player ticks when the player is not revisiting.
3. `CommunityServerLevelRespawnMixin` — removes the temporary `one_hp` max-health modifier on hub respawn.
4. `CommunityPetAngerMixin` — prevents PetWolf/PetBee from treating all players as hostile under Universal Anger.
5. `CommunityItemStackIterator` + `CommunityServerLevelMineCleanupMixin` — traverses nested bundle/container item stacks during mine cleanup, and uses `isMineCompleted` for the second respawn cleanup condition.
6. `CommunityResultSlotMixin` — refreshes the Artisan Crafting result after taking a result.
7. `CommunityServerGamePacketListenerRespawnMixin` — clamps mine respawn Y coordinates to the world bounds.
8. `CommunityShieldItemMixin` — restores the normal Item.use result path for shield use.
9. `CommunityWorldEffectsMixin` — corrects the Rabbit spawn effect and Wither Skeleton spawn-egg icon.
10. `CommunityWorldEffectBuilderMixin` — fixes the builder's tick callback wiring and multiplayerOnly behavior.
11. `CommunityServerPlayerSoulLinkMixin` — prevents recursive magic-damage re-entry in Soul Link.
12. `CommunityWardenMixin` — redirects the mob-head timer write to the rocket timer.
13. `CommunityPlayerUnlocksMixin` — restores the Dragon Fire unlock condition.
14. `CommunityDimensionGeneratorMixin` + `BiomeTagsProvider` — writes the missing biome tags for generated mine dimensions, which are required by structure placement.
15. `CommunityMineCraftingMenuSoulLinkMixin` — hides Soul Link in true single-player sessions while retaining it for LAN sessions.

Adapted source retains attribution to the community project. The original project is LGPL-3.0-or-later; the full license text is included at `source/craftminefixes/src/main/resources/LICENSE-LGPL-3.0-or-later.txt`.

## Deferred pending NeoForge-specific implementation

- Structure/worldgen data is now handled by `CommunityDimensionGeneratorMixin` and the adapted `BiomeTagsProvider`, which write the missing mine-dimension biome tags after `DimensionGenerator.generateDimension`. This uses MixinExtras local capture against the exact 25w14craftmine method. Runtime validation of all generated tags and structure placement is still required.
- Fabric metadata/access-widener and Fabric loader setup are not copied into the NeoForge runtime.
- The community patch does not contain a demonstrated underwater oxygen-consumption fix.

## Validation

The first CI attempt did not reach Java compilation: this module's `gradle.properties` contained a developer-local proxy at `127.0.0.1:7890`, which is unavailable on GitHub-hosted runners. Those machine-local proxy settings have now been removed from this module. A new CI attempt is triggered by the latest commits. Compilation and in-game behavior must still be checked before merging.

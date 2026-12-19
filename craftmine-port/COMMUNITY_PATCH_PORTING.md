# Community Craftmine patch port — NeoForge

Source project: https://github.com/zly2006/25w14craftmine-Bug-Fixes
Source snapshot: master, reviewed from the community patch mirror in this repository.
Target: `source/craftminefixes` (NeoForge 25w14craftmine).

## Ported into the NeoForge module

- `CommunityMineCraftingMenuMixin`: cancels THROW clicks in MineCraftingMenu to prevent the reported freeze/invalid menu state.
- `CommunityServerPlayerTickMixin`: processes completed mines during player ticks when the player is not revisiting.
- `CommunityServerLevelRespawnMixin`: removes the `one_hp` max-health modifier when respawning into the hub.
- `CommunityPetAngerMixin`: prevents PetWolf/PetBee from treating all players as hostile under Universal Anger.

These are adapted mixins, not a binary/Fabric mod copy. The adapted files carry attribution and the source project's LGPL-3.0-or-later licensing notice.

## Not ported yet

The remaining source patch set is not safe to copy verbatim:
- Dimension generation/tag generation uses Fabric-side data-generation setup and MixinExtras local capture; it needs a NeoForge-native data/resource generation port and validation of the generated mine-dimension tags.
- Some mixins target intermediary-looking method names (for example `method_69247` and `method_69980`), so their target methods must be resolved against this exact NeoForge/Mojang-mapped game build before porting.
- Several patches depend on MixinExtras wrappers or direct access to fields that may differ in the NeoForge runtime.
- The community patch does not contain a demonstrated fix for underwater oxygen consumption.

## Validation status

Source changes are committed, but this is not yet a verified runtime fix. A full Gradle compile and in-game tests are still required. Test separately: menu THROW, completed-mine reconnect/return, One HP hub respawn, and pet behavior during Universal Anger.

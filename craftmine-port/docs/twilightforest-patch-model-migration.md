# Twilight Forest: patch model migration notes (1.21.5)

Reference: https://docs.neoforged.net/docs/1.21.5/resources/client/models/modelloaders/
Model overhaul: https://docs.neoforged.net/primer/docs/1.21.5/

## Remaining work (not yet implemented)

The old client/model/block/patch classes implement IGeometryLoader, IUnbakedGeometry and BakedModel. Do not replace these with a static geometry alone: the old model reads the block state's NORTH/EAST/SOUTH/WEST properties and consumes the random source to generate the patch shape. Preserve the state-dependent shape and the shaggify flag.

1. Inspect the actual target NeoForge 25w14craftmine.5-beta API before changing imports; the 1.21.5 documentation is a reference, not a guarantee for this snapshot.
2. Migrate PatchModelLoader to UnbakedModelLoader, with StandardModelParameters.parse and an AbstractUnbakedModel implementation returning ExtendedUnbakedGeometry. Preserve the existing loader ID and JSON texture and shaggify fields.
3. A baked geometry collection alone cannot read the current block state. For the state-dependent geometry use a DynamicBlockStateModel and a registered block-state model codec, or the target's supported equivalent. Resolve texture dependencies and preserve particle sprite, render layer and model transforms. Update blockstate JSON if using a custom state model loader.
4. Preserve PatchBlock.AABBFromRandom and the four connection properties. Seed geometry deterministically from position/state; do not use a shared mutable random. Keep the four edge seeds independent of branch execution. Cache by all inputs affecting geometry.
5. Preserve clover's cutout render layer. Check texture atlas lookup, quad baking signatures, and whether geometry must be emitted as unculled faces.
6. Check client event registration and all JSON references together. Test isolated patches, adjacent patches in all directions, shaggified variants and resource reload. Compile only after the planned batch of source changes.

## Related classes

- client/model/block/patch/PatchModelLoader.java
- client/model/block/patch/UnbakedPatchModel.java
- client/model/block/patch/PatchModel.java
- client/model/block/ConditionalMippedModel.java and ReactorDebrisModel.java also use removed BakedModel APIs and need separate migration.

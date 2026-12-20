# 25w14craftmine / NeoForge 21.5 API 迁移笔记

以下差异全部来自本机反编译源码（`D:\MineCraft\ports\ref\mc-src` 为 NeoForge 补丁后的 MC 源，`neoforge-src` 为 NeoForge 0.25w14craftmine.5-beta 源码），移植时按这里的写法改即可，不要凭 1.21.1 记忆写。

## 注册表 / 数据组件 / 物品

- `Registry.get(ResourceLocation)` 返回 `Optional<Holder.Reference<T>>`；`getValue(ResourceLocation)` 返回 `T` 或 `null`；没有 `getHolder`。
- `RegistryAccess.registryOrThrow(ResourceKey)` → `RegistryAccess.lookupOrThrow(ResourceKey)`。
- `BuiltInRegistries.ITEM.getHolder(id)` → `BuiltInRegistries.ITEM.get(id)`。
- `Registries.DATA_COMPONENT_PREDICATE_TYPE` 是 `Registry<DataComponentPredicate.Type<?>>`；`ItemSubPredicate` 类已不存在，`Registries.ITEM_SUB_PREDICATE_TYPE` 也没有了。
- `DataComponentPredicate` 接口移至 `net.minecraft.core.component.predicates`（同包下有 `PotionsPredicate`、`EnchantmentsPredicate` 等）。
- `DataComponentExactPredicate` 类在 `net.minecraft.core.component`：有 `builder()`、`expect(type, value)`、`allOf(...)`、`someOf(...)`、`EMPTY`。
- `Ingredient`：
  - 没有 `EMPTY`、`ItemValue` / `TagValue` / `Value` 这些类。
  - `Ingredient.of(ItemLike)`、`of(ItemLike...)`、`of(Stream<? extends ItemLike>)`、`of(HolderSet<Item>)`。
  - `CODEC` 就是非空 codec（替代 `CODEC_NONEMPTY`）。
  - `getValues()` 返回 `HolderSet<Item>`。
  - 特定物品/数据组件：`DataComponentIngredient.of(false, stack)`、`DataComponentIngredient.of(false, DataComponentType, value, ItemLike...)`，或构造 `new DataComponentIngredient(HolderSet<Item>, DataComponentExactPredicate, boolean strict)`。
  - `ICustomIngredient` 的 `getItems()` 改名 `items()`，返回 `Stream<Holder<Item>>`。
- `WeightedEntry` / `Weight` 类已删除：
  - `Weighted<T>` 是 `net.minecraft.util.random` 下的 record `(T value, int weight)`，带 `codec(Codec<E>)`、`map(Function)`。
  - `WeightedList<E>` 提供 `of`/`builder`/`getRandom`/`unwrap`/`codec`。
  - `WeightedRandom.getTotalWeight(List<T>, ToIntFunction<T>)`；`getRandomItem(RandomSource, List<T>, ToIntFunction<T>)`；`getRandomItem(RandomSource, List<T>, int totalWeight, ToIntFunction<T>)`；`getWeightedItem(List<T>, int, ToIntFunction<T>)`。
- 序列化：`TagParser.parseTag(String)` → `TagParser.parseCompoundFully(String)`（或 `parseCompoundAsArgument`）。

## 食谱 / 数据生成

- `RecipeProvider` 构造器 `(HolderLookup.Provider, RecipeOutput)`；子类实现 `protected abstract void buildRecipes()`；`Runner.createRecipeProvider(HolderLookup.Provider, RecipeOutput)`。
- `RecipeOutput.accept(ResourceKey<Recipe<?>>, Recipe<?>, @Nullable AdvancementHolder)`；`RecipeProvider` 里创建 `ResourceKey.create(Registries.RECIPE, key)`。
- `Ingredient.CODEC` 替代 `CODEC_NONEMPTY`。
- 旧 `RecipeOutput.accept(ResourceLocation, ...)` 与 `RecipeProvider(PackOutput, CompletableFuture<...>)` 都已不适用（LegacyRecipeProvider 已按上面重写，可参考）。
- `ShapedRecipe` / `ShapelessRecipe` 构造器在 1.21.5 有签名变化（拆/合参数时以 `javap` 或反编译源码为准）。
- `GatherDataEvent` 不再提供 `ExistingFileHelper`：
  - 可用方法：`getModContainer()`、`getResourceManager(PackType)`、`getInputs()`、`getGenerator()`、`getLookupProvider()`、`includeDev()`、`includeReports()`、`validate()`。
  - 取输出用 `event.getGenerator().getPackOutput()`；`DataGenerator.addProvider(...)`、`DatapackBuiltinEntriesProvider(output, event.getLookupProvider(), registrySet, conditions, modids)` 仍在。
  - `ExistingFileHelper` 类在整个 NeoForge 21.5 源码里都不存在。
- `SimpleJsonResourceReloadListener<T>` 现在是泛型，继承 `SimplePreparableReloadListener<Map<ResourceLocation, T>>`：
  - 构造器 `(Codec<T>, FileToIdConverter)` 或 `(HolderLookup.Provider, Codec<T>, ResourceKey<? extends Registry<T>>)`。
  - 写法：`extends SimpleJsonResourceReloadListener<JsonElement>`，`super(ExtraCodecs.JSON, FileToIdConverter.json(path))`（`ExtraCodecs.JSON` 在 `net.minecraft.util`）。
- `FileToIdConverter.json(String)` / `registry(ResourceKey)`。

## 事件 / 重载监听

- `net.neoforged.neoforge.event.AddReloadListenerEvent` → **`net.neoforged.neoforge.event.AddServerReloadListenersEvent`**。
- `net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent` → **`net.neoforged.neoforge.client.event.AddClientReloadListenersEvent`**。
- 两者都继承 `SortedReloadListenerEvent`：`addListener(ResourceLocation key, PreparableReloadListener listener)`（需要唯一 key，不能再 `addListener(this)` 单参）；`addDependency(ResourceLocation first, ResourceLocation second)`。
- FML 7.0.10（loader-7.0.10.jar）里 `@EventBusSubscriber` 默认 `Bus.GAME`。`FMLClientSetupEvent`、`RegisterKeyMappingsEvent`、`AddClientReloadListenersEvent`、`EntityRenderersEvent.*`、`GatherDataEvent` 都在 **MOD 总线**上，必须写 `bus = EventBusSubscriber.Bus.MOD`。

## 服务器 / 玩家（25w14craftmine 特有改名）

- `MinecraftServer` 的职责被拆到 `net.minecraft.server.TheGame`：`CommandSourceStack.theGame()`、`ServerPlayer.theGame()`、`ServerLevel.theGame()`、`MinecraftServer.theGame()`。
- `ServerLifecycleHooks.getCurrentServer()` 仍存在，返回 `MinecraftServer`；服务器启动事件（`handleServerStarting`/`handleServerAboutToStart`）所在位置注意与 `TheGame` 对应。
- `TheGame` 提供：`playerList()`、`registryAccess()`、`reloadableRegistries()`（返回 `ReloadableServerRegistries.Holder`，只有 `lookup()` / `getKeys()` / `getLootTable()`，**没有 `get()`**）、`potionBrewing()`、`eventLoop()`。
- `Player` 没有 `getServer()`；`ServerPlayer.theGame()` 或 `ServerLifecycleHooks.getCurrentServer()` 代替。
- `Entity.hurt` 改成 `hurtServer(ServerLevel, DamageSource, float)`：`Player.java:1043`、`Entity.java:1660`、`LivingEntity.java:1163`；`player.attack(Entity)` 内部调用 `livingentity2.hurtServer(serverlevel, damagesource, f8)`（`Player.java:1393`）。mixin 的 `@WrapOperation` target 要改。
- `Inventory.getPlayer()` 存在（字段 `player` 仍为 private）。

## 渲染

- `EntityModel<T extends EntityRenderState>`；`Model.renderToBuffer(PoseStack, VertexConsumer, int, int, int)` 是 **final**，不能覆盖；`ModelPart.render(PoseStack, VertexConsumer, int, int)` 与 5 参带 color 的 `render(PoseStack, VertexConsumer, int, int, int)` 都在。
- `PlayerModel extends HumanoidModel<PlayerRenderState>`，非泛型。
- `RenderLayer<S extends EntityRenderState, M extends EntityModel<? super S>>`，抽象 `render(PoseStack, MultiBufferSource, int, S, float, float)`。
- `PlayerRenderState` 字段：`id`（实体 id，`PlayerRenderer` 里从 `entity.getId()` 赋值）、`skin`、`name`、`isInvisible`、`partialTick` 等；`EntityRenderState` 继承 `BaseRenderState`（带扩展数据 map）。
- `HumanoidModel.createMesh(...)` 仍在，可用于自定义层。
- `LivingEntityRenderer<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>>`；`addLayer(RenderLayer<S, M>)`。
- 注册翅膀层：`EntityRenderersEvent.RegisterLayerDefinitions` 里 `e.registerLayerDefinition(WING_LOC, Wing::createLayer)`（在 `FMLClientSetupEvent` 里用旧 `ClientHooks.registerLayerDefinition` 会因加载顺序报 `No model for layer placebo:wings#main`）。
- `EntityRenderersEvent.AddLayers.getSkin(PlayerSkin.Model)` 返回 `EntityRenderer<? extends Player, ?>`，取 `LivingEntityRenderer` 要强转/泛型推断成 `LivingEntityRenderer<AbstractClientPlayer, PlayerRenderState, PlayerModel>`。
- `GuiGraphics.bufferSource()` 已不是公开方法；自绘顶点改用 `gfx.drawSpecial(buffer -> render(..., buffer, ...))`。`RenderType.guiTextured(ResourceLocation)`、`GuiGraphics.innerBlit` 等新 GPU 管线接口还在。
- `RenderSystem.setShader`、`BufferUploader` 已删除；`Tesselator` 还在。
- `Minecraft.getTimer()` → `getDeltaTracker()`，取 `getDeltaTracker().getGameTimeDeltaPartialTick(false)`。
- `ArmorItem` 已删除 → 用 `ItemTags.CHEST_ARMOR`（如 `stack.is(ItemTags.CHEST_ARMOR)`）。
- `EquipmentSlot` 新增 `SADDLE`，`switch` 需要处理。

## 方块实体 / 其它

- `BlockEntityType` 构造器：`(BlockEntitySupplier<? extends T>, Set<Block>)`、`(BlockEntitySupplier<? extends T>, Set<Block>, boolean onlyOpCanSetNbt)`、`(BlockEntitySupplier<? extends T>, Block...)`、`(BlockEntitySupplier<? extends T>, boolean, Block...)`。
- `MappedRegistry.unfreeze(boolean clearTags)`（不是无参）。
- `EntityType.Builder.build(ResourceKey<EntityType<?>>)`。
- `Level` 的 `getServer()` 等注意 TheGame 改造后的类型。
- `Hud`/屏幕类里 `EffectRenderingInventoryScreen` 已删，`InventoryScreen extends AbstractRecipeBookScreen<InventoryMenu>`；`AbstractRecipeBookScreen<T extends RecipeBookMenu>` 构造器 `(T, RecipeBookComponent<?>, Inventory, Component)`（`net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen.java:20,26`）。

## Craftmine 机制（实现阶段会用）

- 矿洞世界 = 逐次生成的 `levelN` 维度：`PrimaryLevelData.levelCount`（NBT 键 `level_count`）；`DimensionGenerator.generateDimension` 里 `serverleveldata.incrementAndGetLevelCount()`；`ServerPlayer.onMineEntered()` → `playerUnlocks.onMineEnter()`；`MineCraftingMenu.getNextLevel()` 返回 `getLevelCount()+1`。
- 语言键：`mine.enter` = `Entering Mine in: %s seconds`、`minecraftlike.pack_name` = `Level %s`、`advancements.adventure.enter_a_mine.description` = `Enter a Mine`。
- 神化阶段 `dev.shadowsoffire.apotheosis.tiers.WorldTier`：枚举 `HAVEN`、`FRONTIER`、`ASCENT`、`SUMMIT`、`PINNACLE`；`getTier(Player)` 读 `Attachments.WORLD_TIER`；`setTier(Player, WorldTier)` 发 `WorldTierPayload`、应用/移除 `TierAugment`（`Target.PLAYERS`）、`awardStat(WORLD_TIERS_ACTIVATED)`；解锁目前通过成就 `Apoth.Advancements.WORLD_TIER_*`（`isUnlocked`）；`AdventureConfig.enableManualWorldTierChanges=true`；`WorldTierCommand` / `WorldTierSelectScreen` 可手动切换。
- 暮色森林传送门：`src/main/java/twilightforest/block/TFPortalBlock.java`（`tryToCreatePortal` line 152、`entityInside` line 214、`getPortalDestination` line 283），`src/main/java/twilightforest/events/ProgressionEvents.java:221-271`（`checkForPortalCreation` 在 line 267 调 `tryToCreatePortal`）。

## 物品 API（1.21.5 基线，25w14craftmine 编译日志已确认）

- `SwordItem`、`DiggerItem`、`PickaxeItem` 等旧硬编码工具类已删除；`Tier` 已改为 `ToolMaterial`。不要继续继承旧类，优先让自定义物品继承 `Item`，通过 `Item.Properties#sword` / `pickaxe` / `tool` 等方法写入工具数据组件。
- 武器/工具行为由 `WEAPON`、`TOOL`、`ATTRIBUTE_MODIFIERS`、`MAX_DAMAGE`、`DAMAGE` 等数据组件承载；自定义物品如需额外行为，保留自定义 `Item` 子类，但不要依赖已删除的 `SwordItem` 静态辅助方法。
- 1.21.5 交互结果已整合：`InteractionResultHolder<ItemStack>` 不再作为物品 `use` 的返回类型；按目标快照实际 `Item#use` 签名返回 `InteractionResult`，需要替换手持物品时用对应的成功结果携带新 `ItemStack`。`UseAnim` 也应按目标映射检查是否已改名，不能直接沿用 1.21.1 导入。
- 参考：NeoForge 21.5 Porting Primer 的 “Weapons, Tools, and Armor” 章节。25w14craftmine 在此基础上还有额外 API 变化，最终以本机反编译源码和 CI 为准。

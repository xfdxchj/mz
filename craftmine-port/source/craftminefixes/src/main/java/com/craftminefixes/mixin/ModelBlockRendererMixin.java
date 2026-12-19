package com.craftminefixes.mixin;

import net.minecraft.client.renderer.block.ModelBlockRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Fix for NeoForge #2246 (black blocks for grass, levers, torches, ... on 25w14craftmine).
 *
 * NeoForge's per-part AO handling passes recomputeLight=false for uncullable quads, but also
 * passes light=-1. When perPartAO makes this part take the flat-shaded path, the light value
 * is never computed, so the quad is rendered black. Recompute it (same fix as upstream PR #2105).
 */
@Mixin(ModelBlockRenderer.class)
public abstract class ModelBlockRendererMixin {
    @ModifyArg(
        method = "tesselateWithAO(Lnet/minecraft/world/level/BlockAndTintGetter;Ljava/util/List;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/PoseStack;Ljava/util/function/Function;ZIZI)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/block/ModelBlockRenderer;renderModelFaceFlat(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;IIZLcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Ljava/util/List;Lnet/minecraft/client/renderer/block/ModelBlockRenderer$CommonRenderStorage;)V",
            ordinal = 1
        ),
        index = 5
    )
    private boolean craftminefixes$recomputeLightForUncullableQuads(boolean recompute) {
        return true;
    }
}

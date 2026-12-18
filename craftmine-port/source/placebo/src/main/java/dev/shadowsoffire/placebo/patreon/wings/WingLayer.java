package dev.shadowsoffire.placebo.patreon.wings;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.shadowsoffire.placebo.patreon.PatreonUtils.WingType;
import dev.shadowsoffire.placebo.patreon.WingsManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Entity;

public class WingLayer extends RenderLayer<PlayerRenderState, PlayerModel> {

    public WingLayer(RenderLayerParent<PlayerRenderState, PlayerModel> playerModelIn) {
        super(playerModelIn);
    }

    @Override
    public void render(PoseStack stack, MultiBufferSource buf, int packedLightIn, PlayerRenderState state, float limbSwing, float limbSwingAmount) {
        if (state.id <= 0 || Minecraft.getInstance().level == null) return;
        Entity entity = Minecraft.getInstance().level.getEntity(state.id);
        if (!(entity instanceof AbstractClientPlayer player)) return;
        if (WingsManager.DISABLED.contains(player.getUUID())) return;
        WingType type = WingsManager.getType(player.getUUID());
        if (type != null) {
            stack.pushPose();
            type.model.get().render(stack, buf, packedLightIn, OverlayTexture.NO_OVERLAY, player, state.partialTick, type);
            stack.popPose();
        }
    }

}

package vazkii.patchouli.neoforge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import vazkii.patchouli.xplat.IClientXplatAbstractions;
import java.util.ArrayList;
import java.util.List;

public class NeoForgeClientXplatImpl implements IClientXplatAbstractions {
    @Override
    public void renderForMultiblock(BlockState state, BlockPos pos, BlockAndTintGetter multiblock, PoseStack ps, MultiBufferSource buffers, RandomSource rand) {
        if (state.getRenderShape() == RenderShape.INVISIBLE) return;
        BlockRenderDispatcher renderer = Minecraft.getInstance().getBlockRenderer();
        BlockStateModel model = renderer.getBlockModel(state);
        List<BlockModelPart> parts = new ArrayList<>();
        model.collectParts(rand, parts);
        renderer.renderBatched(state, pos, multiblock, ps, buffers::getBuffer, false, parts);
    }
}

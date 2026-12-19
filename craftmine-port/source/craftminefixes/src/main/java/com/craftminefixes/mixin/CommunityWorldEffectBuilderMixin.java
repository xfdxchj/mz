package com.craftminefixes.mixin;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.mines.WorldEffect;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Fixes the builder's tick callback list being wired to the mine-enter callback list. */
@Mixin(WorldEffect.Builder.class)
public abstract class CommunityWorldEffectBuilderMixin {
    @Shadow @Final private List<Consumer<ServerLevel>> onMineTick;

    /**
     * @author community-patch
     * @reason This method incorrectly makes the effect multiplayer-only.
     */
    @Overwrite
    public WorldEffect.Builder multiplayerOnly() {
        return (WorldEffect.Builder) (Object) this;
    }

    @Redirect(
        method = "build",
        at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/mines/WorldEffect$Builder;onMineEnter:Ljava/util/List;", ordinal = 2)
    )
    private List<Consumer<ServerLevel>> craftminefixes$useTickCallbacks(WorldEffect.Builder builder) {
        return this.onMineTick;
    }
}

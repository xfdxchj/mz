package com.craftminefixes.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MineCraftingMenu;
import net.minecraft.world.level.mines.WorldEffect;
import net.minecraft.world.level.mines.WorldEffects;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Avoids offering Soul Link in a true single-player mine, where the effect has no partner.
 * LAN sessions with more than one connected player retain the effect.
 */
@Mixin(MineCraftingMenu.class)
public abstract class CommunityMineCraftingMenuSoulLinkMixin {
    @Shadow @Final private Optional<ServerPlayer> serverPlayer;

    @Redirect(
        method = "slotsChanged",
        at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;toList()Ljava/util/List;")
    )
    private List<WorldEffect> craftminefixes$hideSoulLinkInSinglePlayer(Stream<WorldEffect> effects) {
        List<WorldEffect> available = new ArrayList<>(effects.toList());
        if (this.serverPlayer.isPresent()
                && this.serverPlayer.get().theGame().server().getPlayerCount() == 1) {
            available.remove(WorldEffects.SOUL_LINK);
        }
        return available;
    }
}

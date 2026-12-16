package net.rtxyd.fallen.lib.runtime.forgemod.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.Common;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.Cooldowns;
import net.rtxyd.fallen.lib.runtime.forgemod.util.GameLifecycleHelper;
import net.rtxyd.fallen.lib.runtime.forgemod.util.IExtraDamageTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerMixin {

    @Inject(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isSprinting()Z", ordinal = 1))
    private void fallenl_receiveVanillaCrit(Entity target, CallbackInfo ci) {
        Player p = (Player)(Object)this;
        if (!(p.isSprinting()) && !p.level().isClientSide) {
            GameLifecycleHelper.submitContextCall(Common.ContextKeys.VANILLA_CRIT_MARK, () -> true);
        }
    }

    @ModifyArg(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private DamageSource fallenl_receiveDamageSource(DamageSource source) {
        Player p = (Player)(Object)this;
        Boolean flag = GameLifecycleHelper.callAndRemoveIfSameTickFirst(Common.ContextKeys.VANILLA_CRIT_MARK, GameLifecycleHelper.EMPTY_EX);
        if (flag == null) return source;
        if (flag && !p.level().isClientSide) {
            ((IExtraDamageTags)source).fallen_lib$addTag(Common.Tags.VANILLA_CRIT);
            GameLifecycleHelper.removeWithoutCall(Common.ContextKeys.VANILLA_CRIT_MARK);
        }
        return source;
    }
}

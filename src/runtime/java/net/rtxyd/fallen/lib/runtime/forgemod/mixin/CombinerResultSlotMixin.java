package net.rtxyd.fallen.lib.runtime.forgemod.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.minecraft.CombinerResultOnTakeEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = {"net.minecraft.world.inventory.ItemCombinerMenu$2"})
public class CombinerResultSlotMixin {
    @Inject(method = "onTake", at = @At(value = "HEAD"))
    public void fallenl_hookOnTake(Player player, ItemStack stack, CallbackInfo ci) {
        if (player.level().isClientSide()) return;
        NeoForge.EVENT_BUS.post(new CombinerResultOnTakeEvent((Slot)(Object)this, player, stack));
    }
}

package net.rtxyd.fallen.lib.runtime.forgemod.patch.inserters;

import dev.shadowsoffire.apotheosis.affix.AffixInstance;
import dev.shadowsoffire.apotheosis.affix.ItemAffixes;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.rtxyd.fallen.lib.api.annotation.FallenInserter;
import net.rtxyd.fallen.lib.api.annotation.Notes;
import net.rtxyd.fallen.lib.api.annotation.Params;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.event.AffixApplyEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.event.AffixSetEvent;
import net.rtxyd.fallen.lib.type.util.patch.IInserterContext;
import net.rtxyd.fallen.lib.util.INull;
import net.rtxyd.fallen.lib.util.patch.InserterType;

public class Inserters {
    private static boolean applyRecurseFlag = false;
    private static boolean setRecurseFlag = false;
    @FallenInserter(value = InserterType.BEFORE_MODIFY_ARG, params = @Params(catchOuterArgs = {0, 1}, modifyArg = 1))
    @Notes(argTypes = {ItemStack.class, AffixInstance.class, DynamicHolder.class, Float.class}, receiverType = ItemAffixes.Builder.class, retType = {})
    // 0 is item, 1 is affix instance
    // dev.shadowsoffire.apotheosis.affix.AffixHelper
    // .applyAffix(Lnet/minecraft/world/item/ItemStack;Ldev/shadowsoffire/apotheosis/affix/AffixInstance;)V
    // ItemAffixes.Builder.put(DynamicHolder<? extends Affix>, float level)
    // INVOKEVIRTUAL
    // dev/shadowsoffire/apotheosis/affix/ItemAffixes$Builder.put (Ldev/shadowsoffire/placebo/reload/DynamicHolder;F)Ldev/shadowsoffire/apotheosis/affix/ItemAffixes$Builder;
    public static AffixInstance hookAffixApply(IInserterContext<ItemAffixes.Builder, INull> ctx, Object... args) {
        if (applyRecurseFlag) return (AffixInstance) args[1];
        AffixApplyEvent event = new AffixApplyEvent((ItemStack) args[0], (AffixInstance) args[1], ctx.receiver());
        applyRecurseFlag = true;
        NeoForge.EVENT_BUS.post(event);
        applyRecurseFlag = false;
        return event.getAffix();
    }

    // 0 is ItemAffixes
    // dev.shadowsoffire.apotheosis.affix.AffixHelper
    // .setAffixes(Lnet/minecraft/world/item/ItemStack;Ldev/shadowsoffire/apotheosis/affix/ItemAffixes;)V
    // INVOKEVIRTUAL
    // net/minecraft/world/item/ItemStack.set (Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;
    @FallenInserter(value = InserterType.BEFORE_MODIFY_ARG, params = @Params(modifyArg = 0))
    @Notes(argTypes = {ItemStack.class, DynamicHolder.class, AffixInstance.class}, receiverType = ItemStack.class, retType = {})
    public static ItemAffixes hookAffixSet(IInserterContext<ItemStack, INull> ctx, Object... args) {
        if (setRecurseFlag) return (ItemAffixes) args[0];
        AffixSetEvent event = new AffixSetEvent(ctx.receiver(), (ItemAffixes) args[0]);
        setRecurseFlag = true;
        NeoForge.EVENT_BUS.post(event);
        setRecurseFlag = false;
        return event.getBuilder().build();
    }
}

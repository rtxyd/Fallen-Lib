package net.rtxyd.fallen.lib.runtime.forgemod.mixin.apoth;

import dev.shadowsoffire.apothic_attributes.impl.AttributeEvents;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.Common;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.ApothCritContext;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.CritEventHelper;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.IApothCritContextAccess;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.event.ApothCritStartEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.event.ApothCritFinishedEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.event.ApothCritIterateEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AttributeEvents.class, remap = false)
public abstract class ApothCritMixin implements IApothCritContextAccess {

    @Inject(method = "apothCriticalStrike", at = @At("HEAD"), cancellable = true)
    private void fallenl_beforeCrit(LivingIncomingDamageEvent e, CallbackInfo ci) {
        LivingEntity attacker = e.getSource().getEntity() instanceof LivingEntity le ? le : null;
        ApothCritContext context = CritEventHelper.getEventApothCritContext(e);
        if (attacker == null) return;
        ApothCritStartEvent event = new ApothCritStartEvent(attacker, e.getSource(), e.getEntity(), context.wrap());
        NeoForge.EVENT_BUS.post(event);
        if (event.isCanceled()) {
            context.disableCritFor(e.getSource());
        }
        if (e.getSource().is(Common.Tags.VANILLA_CRIT)) {
            context.addVanillaCrit();
        }
    }

    @ModifyConstant(
            method = "apothCriticalStrike",
            constant = @Constant(floatValue = 0.85F)
    )
    private float fallenl_critIteration(float critMult, LivingIncomingDamageEvent e) {
        LivingEntity attacker = e.getSource().getEntity() instanceof LivingEntity le ? le : null;
        if (attacker == null) return critMult;
        ApothCritContext context = CritEventHelper.getEventApothCritContext(e);

        ApothCritIterateEvent event = new ApothCritIterateEvent(attacker, e.getSource(), e.getEntity(), critMult, context.wrap());
        NeoForge.EVENT_BUS.post(event);

        context.nextIteration();

        return event.getMultiplier();
    }

    @Inject(method = "apothCriticalStrike", at = @At("TAIL"))
    private void fallenl_critFinish(LivingIncomingDamageEvent e, CallbackInfo ci) {
        ApothCritContext context = CritEventHelper.getEventApothCritContext(e);
        if (context.getIteration() > 0) {
            LivingEntity attacker = e.getSource().getEntity() instanceof LivingEntity le ? le : null;
            if (attacker == null) return;
            ApothCritFinishedEvent event = new ApothCritFinishedEvent(attacker, e.getSource(), e.getEntity(), e.getAmount(), context.wrap());
            NeoForge.EVENT_BUS.post(event);
            e.setAmount(event.getDamage());
        }
    }
}
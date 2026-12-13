package net.rtxyd.fallen.lib.runtime.forgemod.addon.minecraft.cooldown;

import net.minecraft.resources.ResourceLocation;
import net.rtxyd.fallen.lib.runtime.forgemod.FallenLib;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.Cooldowns;
import net.rtxyd.fallen.lib.util.ins_attr.InsAttributeModifier;

import java.util.HashMap;
import java.util.Map;

public class CooldownHandler implements ICooldownHandler {
    final CooldownContainer container;
    Map<Cooldowns.IDMatcher, InsAttributeModifier> globalModifier = new HashMap<>();
    final CooldownAttribute attr = CooldownAttribute.of(FallenLib.id("dummy"), -1, -1);

    public CooldownHandler() {
        this.container = new CooldownContainer();
    }

    @Override
    public void startCooldown(ResourceLocation id, long gameTime, int cooldown, boolean isModifiable) {
        if (isModifiable) {
            startFlex(id, gameTime, cooldown);
        } else {
            startUnmodifiable(id, gameTime, cooldown);
        }
    }

    private void startUnmodifiable(ResourceLocation id, long gameTime, int cooldown) {
        container.put(id, CooldownAttribute.ofUnmodifiable(id, gameTime, cooldown));
    }

    private void startFlex(ResourceLocation id, long gameTime, int cooldown) {
        container.put(id, CooldownAttribute.of(id, gameTime, cooldown));
    }

    @Override
    public boolean isOnCooldown(ResourceLocation id, long gameTime) {
        return process(id, gameTime) >= gameTime;
    }

    private long process(ResourceLocation id, long gameTime) {
        tryApplyGlobalModifiers(id);
        long remaining = getAttributeRemaining(id, gameTime);
        if (remaining <= 0) return -1L;
        attr.initPostCalc(remaining);
        return attr.postOutputAndCheckReset(gameTime);
    }

    private void tryApplyGlobalModifiers(ResourceLocation id) {
        for (Map.Entry<Cooldowns.IDMatcher, InsAttributeModifier> entry : globalModifier.entrySet()) {
            if (entry.getKey().checker().test(id)) {
                attr.addModifier(entry.getValue().withLifetime(InsAttributeModifier.Lifetime.INSTANTANEOUS));
            }
        }
    }

    @Override
    public void applyModifier(ResourceLocation id, InsAttributeModifier modifier) {
        container.applyModifier(id, modifier);
    }

    @Override
    public void commitPostModifier(ResourceLocation id, InsAttributeModifier modifier) {
        container.commitPostModifier(id, modifier);
    }

    @Override
    public void commitPostModifierMatches(Cooldowns.IDMatcher matcher, InsAttributeModifier modifier) {
        container.commitPostModifierMatches(matcher, modifier);
    }

    @Override
    public void applyGlobalModifier(Cooldowns.IDMatcher checker, InsAttributeModifier modifier) {
        globalModifier.put(checker, modifier);
    }

    @Override
    public void removeGlobalModifier(Cooldowns.IDMatcher checker) {
        globalModifier.remove(checker);
    }

    @Override
    public void clearGlobalModifier() {
        globalModifier = new HashMap<>();
    }

    @Override
    public long getRemaining(ResourceLocation id, long gameTime) {
        long time = process(id, gameTime);
        if (time < 0) return -1L;
        return Math.max(0L, time - gameTime);
    }

    @Override
    public long getAttributeRemaining(ResourceLocation id, long gameTime) {
        long time = container.getAttributeCooledTime(id);
        if (time < 0) return -1L;
        return Math.max(0L, time - gameTime);
    }

    @Override
    public void clear(ResourceLocation id) {
        container.clear(id);
    }
}

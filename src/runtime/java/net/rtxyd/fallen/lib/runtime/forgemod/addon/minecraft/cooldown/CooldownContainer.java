package net.rtxyd.fallen.lib.runtime.forgemod.addon.minecraft.cooldown;

import net.minecraft.resources.ResourceLocation;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.Cooldowns;
import net.rtxyd.fallen.lib.util.ins_attr.InsAttributeModifier;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

public class CooldownContainer {
    Map<ResourceLocation, CooldownAttribute> byId;

    public CooldownContainer(Map<ResourceLocation, CooldownAttribute> byId) {
        this.byId = byId;
    }

    void put(ResourceLocation id, CooldownAttribute cooldownAttribute) {
        byId.put(id, cooldownAttribute);
    }

    public long getAttributeCooledTime(ResourceLocation id) {
        CooldownAttribute attr = byId.get(id);
        if (Objects.nonNull(attr)) {
            return attr.outputAlt();
        }
        return -1L;
    }

    public void applyModifier(ResourceLocation id, InsAttributeModifier modifier) {
        CooldownAttribute attr = byId.get(id);
        if (attr instanceof CooldownAttribute.Unmodifiable) return;
        if (Objects.nonNull(attr)) {
            attr.addModifier(modifier);
        }
    }

    public void applyModifiers(ResourceLocation id, Stream<InsAttributeModifier> modifiers) {
        CooldownAttribute attr = byId.get(id);
        if (attr instanceof CooldownAttribute.Unmodifiable) return;
        if (Objects.nonNull(attr)) {
            modifiers.forEach(attr::addModifier);
        }
    }

    public void commitPostModifier(ResourceLocation id, InsAttributeModifier modifier) {
        CooldownAttribute attr = byId.get(id);
        if (attr instanceof CooldownAttribute.Unmodifiable) return;
        if (Objects.nonNull(attr)) {
            attr.commitPostCalc(modifier);
        }
    }

    public void clear(ResourceLocation id) {
        byId.remove(id);
    }

    public void clean(long gameTime) {
        byId.values().removeIf(e -> {
            return e.getStartTime() + e.cooldown <= gameTime;
        });
    }

    public void commitPostModifierMatches(Cooldowns.IDMatcher matcher, InsAttributeModifier modifier) {
        byId.values().forEach(a -> {
            if (matcher.matches(a.getId())) {
                a.commitPostCalc(modifier);
            }
        });
    }

    public long process(ResourceLocation id, long gameTime, Stream<InsAttributeModifier> modifiers) {
        CooldownAttribute attr = byId.get(id);
        if (attr instanceof CooldownAttribute.Unmodifiable) return -1;
        if (Objects.nonNull(attr)) {
            modifiers.forEach(attr::addModifier);
            long time = attr.outputAlt();
            long remaining = Math.clamp(time - gameTime, 0L, CooldownHandler.MAX_COOLDOWN_TICKS);
            if (remaining <= 0) return -1L;

            attr.initPostCalc(remaining);
            return attr.postOutputAndCheckReset(gameTime);
        }
        return -1;
    }
}

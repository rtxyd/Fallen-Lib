package net.rtxyd.fallen.lib.runtime.forgemod.addon.minecraft.cooldown;

import net.minecraft.resources.ResourceLocation;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.Cooldowns;
import net.rtxyd.fallen.lib.util.ins_attr.InsAttributeModifier;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class CooldownContainer {
    Map<ResourceLocation, CooldownAttribute> byId = new HashMap<>();

    public void put(ResourceLocation id, CooldownAttribute cooldownAttribute) {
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

    public void commitPostModifierMatches(Cooldowns.IDMatcher matcher, InsAttributeModifier modifier) {
        byId.values().forEach(a -> {
            if (matcher.checker().test(a.getId())) {
                a.commitPostCalc(modifier);
            }
        });
    }
}

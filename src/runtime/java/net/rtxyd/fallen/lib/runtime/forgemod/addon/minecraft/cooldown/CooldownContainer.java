package net.rtxyd.fallen.lib.runtime.forgemod.addon.minecraft.cooldown;

import net.minecraft.resources.ResourceLocation;
import net.rtxyd.fallen.lib.util.ins_attr.InsAttributeModifier;

import java.util.*;

public class CooldownContainer {
    Map<ResourceLocation, CooldownAttribute> byId = new HashMap<>();

    public void put(ResourceLocation id, CooldownAttribute cooldownAttribute) {
        byId.put(id, cooldownAttribute);
    }

    public long getCooledTime(ResourceLocation id) {
        CooldownAttribute attr = byId.get(id);
        if (Objects.nonNull(attr)) {
            return attr.outputAlt();
        }
        return -1L;
    }

    public void applyModifier(ResourceLocation id, InsAttributeModifier modifier) {
        CooldownAttribute attr = byId.get(id);
        if (Objects.nonNull(attr)) {
            attr.addModifier(modifier);
        }
    }

    public void clear(ResourceLocation id) {
        byId.remove(id);
    }
}

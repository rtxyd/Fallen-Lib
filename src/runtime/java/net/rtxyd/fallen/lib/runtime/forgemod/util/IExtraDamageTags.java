package net.rtxyd.fallen.lib.runtime.forgemod.util;

import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;

public interface IExtraDamageTags {

    void fallen_lib$addTag(TagKey<DamageType> tag);

    void fallen_lib$removeTag(TagKey<DamageType> tag);

    static void addDamageType(DamageSource source, TagKey<DamageType> damageType) {
        ((IExtraDamageTags) source).fallen_lib$addTag(damageType);
    }
}

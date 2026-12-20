package net.rtxyd.fallen.lib.runtime.forgemod.mixin;

import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.rtxyd.fallen.lib.runtime.forgemod.util.IExtraDamageTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashSet;
import java.util.Set;

/**
 * Apoth also implemented this, but this feature assumes it's not loaded,
 * if apoth is not loaded, we need this implementation instead.
 */
@Mixin(value = DamageSource.class, remap = false)
public class DamageSourceMixin implements IExtraDamageTags {

    @Unique
    private Set<TagKey<DamageType>> fallen_lib$extraTags = null;

    @Inject(at = @At("RETURN"), method = "is(Lnet/minecraft/tags/TagKey;)Z", cancellable = true)
    public void fallen_lib_isSourceInExtraTags(TagKey<DamageType> tag, CallbackInfoReturnable<Boolean> cir) {
        if (this.fallen_lib$extraTags != null && this.fallen_lib$extraTags.contains(tag)) {
            cir.setReturnValue(true);
        }
    }

    @Override
    public void fallen_lib$addTag(TagKey<DamageType> tag) {
        this.fallen_lib$getOrCreateExtraTags().add(tag);
    }

    @Override
    public void fallen_lib$removeTag(TagKey<DamageType> tag) {
        this.fallen_lib$getOrCreateExtraTags().remove(tag);
    }

    @Unique
    private Set<TagKey<DamageType>> fallen_lib$getOrCreateExtraTags() {
        if (this.fallen_lib$extraTags == null) {
            this.fallen_lib$extraTags = new HashSet<>();
        }
        return this.fallen_lib$extraTags;
    }
}

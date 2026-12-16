package net.rtxyd.fallen.lib.runtime.forgemod.addon;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.rtxyd.fallen.lib.runtime.forgemod.FallenLib;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.ApothCritContext;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.minecraft.cooldown.CooldownHandler;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.minecraft.cooldown.ICooldownHandler;
import net.rtxyd.fallen.lib.runtime.forgemod.util.CallKey;
import net.rtxyd.fallen.lib.runtime.forgemod.util.GameLifecycleHelper;
import net.rtxyd.fallen.lib.util.call.ContextKey;

import java.util.function.Function;

public class Common {

    public static final boolean CURIOS_LOADED = ModList.get().isLoaded("curios");
    public static final boolean APOTH_LOADED = ModList.get().isLoaded("apotheosis");
    public static final ResourceLocation SHOULD_CRIT_MARK = FallenLib.id("should_crit");

    public static void bootstrap(IEventBus bus) {
        DeferredRegisters.register(bus);
        AttachmentTypes.bootstrap();
        ContextKeys.bootstrap();
    }

    public static class ContextKeys {
        public static final CallKey<Boolean> VANILLA_CRIT_MARK = GameLifecycleHelper.registerCallKey("fallen_lib.vanilla.crit_mark");
        public static void bootstrap() {};
    }

    public static class DeferredRegisters {
        public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, FallenLib.MODID);
        public static void register(IEventBus bus) {
            ATTACHMENT_TYPES.register(bus);
        }
    }

    public static class Tags {
        public static final TagKey<DamageType> VANILLA_CRIT = TagKey.create(Registries.DAMAGE_TYPE, FallenLib.id("is_vanilla_crit"));
    }

    public static class AttachmentTypes {
        public static final AttachmentType<ICooldownHandler> CD_HANDLER =
                AttachmentType.<ICooldownHandler>builder(CooldownHandler::new)
                        .serialize(CooldownHandler.CODEC.xmap(Function.identity(), b -> (CooldownHandler) b))
                        .build();
        public static final AttachmentType<ApothCritContext> APOTH_CRIT_CONTEXT =
                AttachmentType.<ApothCritContext>builder(ApothCritContext::create).build();
        static {
            DeferredRegisters.ATTACHMENT_TYPES.register("cd_handler", () -> CD_HANDLER);
        }
        public static void bootstrap() {};
    }
}

package net.rtxyd.fallen.lib.runtime.forgemod.util;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.level.Level;

public class VisualUtil {
    /**
     * Client add particles like {@literal ServerLevel.sendParticles}
     */
    public static void addParticles(
            Level level,
            ParticleOptions particle,
            double x, double y, double z,
            int count,
            double offsetX, double offsetY, double offsetZ,
            double speed
    ) {
        for (int i = 0; i < count; i++) {
            level.addParticle(
                    particle,
                    x + (level.random.nextDouble() * 2 - 1) * offsetX,
                    y + (level.random.nextDouble() * 2 - 1) * offsetY,
                    z + (level.random.nextDouble() * 2 - 1) * offsetZ,
                    (level.random.nextDouble() * 2 - 1) * speed,
                    (level.random.nextDouble() * 2 - 1) * speed,
                    (level.random.nextDouble() * 2 - 1) * speed
            );
        }
    }
}

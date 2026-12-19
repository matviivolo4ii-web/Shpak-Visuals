package com.shpakvisuals.effects;

import com.shpakvisuals.ShpakVisualsClient;
import com.shpakvisuals.config.ShpakVisualsConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.concurrent.ThreadLocalRandom;

/** Lightweight ambient particles spawned into the actual client world. */
public final class AmbientEffects {
    private AmbientEffects() {
    }

    public static void tick(MinecraftClient client) {
        ShpakVisualsConfig config = ShpakVisualsClient.CONFIG;
        if (config == null || !config.enabled || !config.ambientParticles) return;

        ClientPlayerEntity player = client.player;
        ClientWorld world = client.world;
        if (player == null || world == null) return;

        float density = config.currentSettings().particleDensity * config.qualityParticleScale();
        if (density <= 0.001f) return;

        ThreadLocalRandom random = ThreadLocalRandom.current();
        // At maximum density this averages to just under one spawn attempt per second.
        if (random.nextFloat() > 0.045f * density) return;

        int count = config.quality.equals("LOW") ? 1 : (random.nextFloat() < density ? 2 : 1);
        for (int i = 0; i < count; i++) {
            double x = player.getX() + random.nextDouble(-11.0, 11.0);
            double y = player.getY() + random.nextDouble(1.0, 8.0);
            double z = player.getZ() + random.nextDouble(-11.0, 11.0);
            BlockPos pos = BlockPos.ofFloored(x, y, z);

            // Keep particles near open spaces and avoid spending time inside solid blocks.
            if (!world.getBlockState(pos).isAir()) continue;
            ParticleEffect particle = chooseParticle(world, random.nextFloat());
            world.addParticle(
                    particle,
                    x, y, z,
                    random.nextDouble(-0.006, 0.006),
                    random.nextDouble(-0.004, 0.008),
                    random.nextDouble(-0.006, 0.006)
            );
        }
    }

    private static ParticleEffect chooseParticle(ClientWorld world, float choice) {
        if (world.getRegistryKey().equals(World.NETHER)) {
            return choice < 0.70f ? ParticleTypes.WHITE_ASH : ParticleTypes.SOUL;
        }
        if (world.getRegistryKey().equals(World.END)) {
            return choice < 0.72f ? ParticleTypes.REVERSE_PORTAL : ParticleTypes.PORTAL;
        }
        if (world.isRaining()) {
            return choice < 0.55f ? ParticleTypes.WHITE_ASH : ParticleTypes.SNOWFLAKE;
        }
        return choice < 0.58f ? ParticleTypes.END_ROD : ParticleTypes.ENCHANT;
    }
}

package pl.zlxzzy.visuals;

import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;

import java.util.concurrent.ThreadLocalRandom;

/** Efekty tylko po stronie klienta - nic nie jest wysyłane na serwer. */
public final class Effects {
    public static long lastHit;
    public static long lastHurt;
    private static int lastHurtTime;
    private static int age;

    private static double rnd(double spread) {
        return (ThreadLocalRandom.current().nextDouble() - 0.5) * spread;
    }

    private static ParticleEffect dust(int rgb, double size) {
        return new DustParticleEffect(rgb, (float) size);
    }

    private static void spawn(MinecraftClient client, ParticleEffect p, double x, double y, double z, double speed) {
        client.world.addParticle(p, x, y, z, rnd(speed), rnd(speed), rnd(speed));
    }

    static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null || client.isPaused()) return;
        age++;

        if (player.hurtTime > lastHurtTime) lastHurt = System.currentTimeMillis();
        lastHurtTime = player.hurtTime;

        if (player.isInvisible() || player.isSpectator()) return;

        double dx = player.getX() - player.prevX;
        double dz = player.getZ() - player.prevZ;
        boolean moving = dx * dx + dz * dz > 0.003;
        double x = player.getX(), y = player.getY(), z = player.getZ();

        Module m = Modules.particles;
        if (m.enabled && age % 2 == 0 && ((m.on("walk") && moving) || m.on("aura"))) {
            ParticleEffect p = switch ((int) m.get("shape")) {
                case 1 -> ParticleTypes.END_ROD;
                case 2 -> ParticleTypes.HEART;
                case 3 -> ParticleTypes.NOTE;
                default -> dust(m.color(), m.get("size"));
            };
            for (int i = 0; i < (int) m.get("amount"); i++) {
                spawn(client, p, x + rnd(2), y + 1 + rnd(2), z + rnd(2), 0.02);
            }
        }

        m = Modules.trail;
        if (m.enabled && moving) {
            int n = (int) m.get("amount");
            for (int i = 0; i < n; i++) {
                double t = (double) i / n;
                client.world.addParticle(dust(m.color(), m.get("size")),
                        x - dx * t, y + m.get("height"), z - dz * t, 0, 0, 0);
            }
        }

        m = Modules.footsteps;
        if (m.enabled && moving && player.isOnGround() && age % 3 == 0) {
            ParticleEffect p = switch ((int) m.get("shape")) {
                case 1 -> ParticleTypes.SMOKE;
                case 2 -> ParticleTypes.END_ROD;
                case 3 -> {
                    BlockState state = client.world.getBlockState(BlockPos.ofFloored(x, y - 0.2, z));
                    yield state.getRenderType() == BlockRenderType.INVISIBLE
                            ? null : new BlockStateParticleEffect(ParticleTypes.BLOCK, state);
                }
                default -> dust(m.color(), 1);
            };
            if (p != null) {
                for (int i = 0; i < (int) m.get("amount"); i++) {
                    spawn(client, p, x + rnd(0.6), y + 0.1, z + rnd(0.6), 0.01);
                }
            }
        }
    }

    static void onAttack(MinecraftClient client, Entity target) {
        if (!(target instanceof LivingEntity living) || !living.isAlive() || client.world == null) return;
        ClientPlayerEntity player = client.player;
        double x = target.getX(), y = target.getY() + target.getHeight() * 0.6, z = target.getZ();
        lastHit = System.currentTimeMillis();

        Module m = Modules.hit;
        if (m.enabled) {
            for (int i = 0; i < (int) m.get("amount"); i++) {
                spawn(client, dust(m.color(), m.get("size")), x + rnd(0.8), y + rnd(0.8), z + rnd(0.8), 0.1);
            }
        }

        // Przybliżony warunek trafienia krytycznego (klient nie dostaje potwierdzenia z serwera).
        boolean crit = player.fallDistance > 0 && !player.isOnGround() && !player.isClimbing()
                && !player.isTouchingWater() && !player.hasVehicle() && !player.isSprinting()
                && player.getAttackCooldownProgress(0.5f) > 0.9f;
        m = Modules.critical;
        if (m.enabled && crit) {
            ParticleEffect p = switch ((int) m.get("shape")) {
                case 1 -> ParticleTypes.ENCHANTED_HIT;
                case 2 -> ParticleTypes.END_ROD;
                default -> ParticleTypes.CRIT;
            };
            for (int i = 0; i < (int) m.get("amount"); i++) spawn(client, p, x, y, z, 0.6);
        }
    }

    private Effects() {}
}

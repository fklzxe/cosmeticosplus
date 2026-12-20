package dev.cosmeticosplus;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DustColorTransitionParticleEffect;
import net.minecraft.util.math.random.Random;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Auras = partículas "dust" que pasan de Color 1 a Color 2.
 * Las gotas, la nieve y las llamas se simulan aquí (posición propia) y dejan una estela de partículas.
 */
public class AuraTicker {
    private static long tick = 0;
    private static final List<Drop> DROPS = new ArrayList<>();

    private static final class Drop {
        double x, y, z, vx, vy, vz; int life; float scale;
        Drop(double x, double y, double z, double vx, double vy, double vz, int life, float scale) {
            this.x = x; this.y = y; this.z = z; this.vx = vx; this.vy = vy; this.vz = vz; this.life = life; this.scale = scale;
        }
    }

    private static DustColorTransitionParticleEffect fx(Vector3f a, Vector3f b, float scale) {
        return new DustColorTransitionParticleEffect(a, b, scale);
    }

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            tick++;
            CosmeticsConfig c = CosmeticsConfig.I;
            ClientPlayerEntity p = mc.player;
            ClientWorld w = mc.world;
            if (p == null || w == null) { DROPS.clear(); return; }
            if (!c.aura || p.isInvisible() || mc.isPaused()) { DROPS.clear(); return; }

            int[] col = CosmeticsConfig.colors(c.auraP, c.auraS, c.auraRainbow);
            Vector3f a = CosmeticsConfig.vec(col[0]), b = CosmeticsConfig.vec(col[1]);
            double x = p.getX(), y = p.getY(), z = p.getZ();
            int n = Math.max(1, Math.round(c.auraDensity * 2));
            Random rnd = w.random;

            switch (c.auraStyle) {
                case 0 -> { // Espiral doble
                    for (int i = 0; i < n; i++) {
                        double ang = tick * 0.28 + i * Math.PI;
                        double yy = ((tick * 0.05) % 2.0);
                        w.addParticle(fx(a, b, 1f), x + Math.cos(ang) * 0.85, y + yy, z + Math.sin(ang) * 0.85, 0, 0, 0);
                        w.addParticle(fx(b, a, 1f), x + Math.cos(ang + Math.PI) * 0.85, y + 2.0 - yy, z + Math.sin(ang + Math.PI) * 0.85, 0, 0, 0);
                    }
                }
                case 1 -> { // Llamas ascendentes
                    for (int i = 0; i < n; i++) {
                        double ang = rnd.nextDouble() * Math.PI * 2, r = 0.25 + rnd.nextDouble() * 0.55;
                        DROPS.add(new Drop(x + Math.cos(ang) * r, y + 0.1, z + Math.sin(ang) * r,
                                (rnd.nextDouble() - .5) * 0.01, 0.06 + rnd.nextDouble() * 0.05, (rnd.nextDouble() - .5) * 0.01, 12 + rnd.nextInt(8), 1.3f));
                    }
                }
                case 2 -> { // Estelar: órbitas + chispas
                    for (int i = 0; i < n; i++) {
                        double ang = tick * 0.12 + i * 2.1;
                        w.addParticle(fx(a, b, 1.1f), x + Math.cos(ang), y + 1.0 + Math.sin(tick * 0.07 + i) * 0.7, z + Math.sin(ang), 0, 0, 0);
                    }
                    if (tick % 2 == 0)
                        w.addParticle(fx(b, a, 0.6f), x + (rnd.nextDouble() - .5) * 1.6, y + rnd.nextDouble() * 2.2, z + (rnd.nextDouble() - .5) * 1.6, 0, 0, 0);
                }
                case 3 -> { // Anillo en el suelo
                    int pts = 6 * n;
                    for (int i = 0; i < pts; i++) {
                        double ang = tick * 0.1 + i * (Math.PI * 2 / pts);
                        w.addParticle(fx(a, b, 1f), x + Math.cos(ang) * 0.95, y + 0.05, z + Math.sin(ang) * 0.95, 0, 0, 0);
                    }
                }
                case 4 -> { // Gotas de agua cayendo alrededor
                    for (int i = 0; i < n; i++) {
                        double ang = rnd.nextDouble() * Math.PI * 2, r = 0.4 + rnd.nextDouble() * 0.9;
                        DROPS.add(new Drop(x + Math.cos(ang) * r, y + 2.7 + rnd.nextDouble() * 0.5, z + Math.sin(ang) * r,
                                0, -0.17 - rnd.nextDouble() * 0.06, 0, 16, 0.8f));
                    }
                    if (tick % 3 == 0) { // salpicadura en el suelo
                        double ang = rnd.nextDouble() * Math.PI * 2, r = 0.4 + rnd.nextDouble() * 0.9;
                        w.addParticle(fx(b, a, 0.6f), x + Math.cos(ang) * r, y + 0.05, z + Math.sin(ang) * r, 0, 0, 0);
                    }
                }
                case 5 -> { // Nieve
                    for (int i = 0; i < n; i++) {
                        double ang = rnd.nextDouble() * Math.PI * 2, r = rnd.nextDouble() * 2.0;
                        DROPS.add(new Drop(x + Math.cos(ang) * r, y + 3.2 + rnd.nextDouble(), z + Math.sin(ang) * r,
                                (rnd.nextDouble() - .5) * 0.03, -0.04 - rnd.nextDouble() * 0.02, (rnd.nextDouble() - .5) * 0.03, 60, 1.0f));
                    }
                }
                case 6 -> { // Rayos
                    if (tick % 7 == 0 && rnd.nextInt(3) != 0) {
                        double px = x + (rnd.nextDouble() - .5) * 1.6, pz = z + (rnd.nextDouble() - .5) * 1.6, py = y + 3.4;
                        for (int i = 0; i < 9; i++) {
                            double nx = px + (rnd.nextDouble() - .5) * 0.7, nz = pz + (rnd.nextDouble() - .5) * 0.7, ny = py - 0.4;
                            for (int k = 0; k < 4; k++) {
                                double t = k / 4.0;
                                w.addParticle(fx(b, a, 0.8f), px + (nx - px) * t, py + (ny - py) * t, pz + (nz - pz) * t, 0, 0, 0);
                            }
                            px = nx; py = ny; pz = nz;
                        }
                    }
                    for (int i = 0; i < n; i++)
                        w.addParticle(fx(a, b, 0.5f), x + (rnd.nextDouble() - .5) * 1.5, y + rnd.nextDouble() * 2.2, z + (rnd.nextDouble() - .5) * 1.5, 0, 0, 0);
                }
                default -> { // Orbes
                    for (int i = 0; i < 3; i++) {
                        double ang = tick * 0.09 + i * 2.094, yy = 1.0 + 0.5 * Math.sin(tick * 0.05 + i * 2);
                        w.addParticle(fx(a, b, 2.4f), x + Math.cos(ang) * 1.1, y + yy, z + Math.sin(ang) * 1.1, 0, 0, 0);
                        double ang2 = ang - 0.25;
                        w.addParticle(fx(b, a, 1.0f), x + Math.cos(ang2) * 1.1, y + yy, z + Math.sin(ang2) * 1.1, 0, 0, 0);
                    }
                }
            }

            // Mover gotas / copos / llamas y dejar estela
            Iterator<Drop> it = DROPS.iterator();
            while (it.hasNext()) {
                Drop d = it.next();
                d.x += d.vx; d.y += d.vy; d.z += d.vz;
                if (--d.life <= 0 || d.y < y - 0.2) { it.remove(); continue; }
                w.addParticle(fx(a, b, d.scale), d.x, d.y, d.z, 0, 0, 0);
            }
            if (DROPS.size() > 2500) DROPS.subList(0, DROPS.size() - 2500).clear();
        });
    }
}

package de.zyk1or.tweaks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class Effects {
    public static final String[] TYPES = {"Shockwave", "Vortex", "Comet Swarm", "Totem-Ringe", "Säule", "Stern"};
    public static final int KILL = 1;
    public static final int TOTEM = 2;
    public static final int MACE = 0;
    /** So lange gehören Totem-Pop, Kill und Mace-Smash zum selben Treffer. */
    private static final long SAME_HIT_MS = 900L;

    private static final List<Active> ACTIVE = new ArrayList<>();
    private static final Map<Integer, Long> ATTACKED = new HashMap<>();
    /** Letzter Totem-Pop oder Kill pro Entity. */
    private static final Map<Integer, Recent> RECENT = new HashMap<>();
    private static Entity maceTarget;
    private static long maceTime;

    public static int color(Config.Effect e) {
        float hue = e.rainbow ? (System.currentTimeMillis() % 3000L) / 3000.0F : e.hue % 0.999F;
        return 0xFFFFFF & MathHelper.hsvToRgb(hue, e.sat, e.bri);
    }

    private static Active add(Config.Effect shape, Config.Effect colors, Vec3d pos, int entityId, int kind) {
        if (!Zyk.cfg.modEnabled || ACTIVE.size() > 20) return null;
        Active a = new Active(pos.add(0.0, shape.height, 0.0), shape.type, color(colors), colors.shiny, shape.size,
                shape.density, System.currentTimeMillis(), 900.0F / Math.max(0.1F, shape.speed), colors.alpha, entityId, kind);
        ACTIVE.add(a);
        return a;
    }

    /** Vorschau aus dem Menü. */
    public static void preview(Config.Effect e, Vec3d pos) {
        add(e, e, pos, -1, TOTEM);
    }

    /** Totem-Pop (kind = TOTEM) oder Kill (kind = KILL). */
    public static void pop(Config.Effect e, Entity entity, int kind) {
        if (!e.on) return;
        long now = System.currentTimeMillis();
        int id = entity.getId();
        Recent old = RECENT.get(id);
        if (kind == KILL && old != null && old.kind == TOTEM && now - old.time < SAME_HIT_MS) return;

        // War für diesen Treffer schon ein Mace-Effekt da, wird er je nach Modus ersetzt.
        boolean hadMace = ACTIVE.removeIf(a -> Zyk.cfg.macePopMode != 2 && a.entityId == id && a.kind == MACE
                && now - a.start < SAME_HIT_MS);
        RECENT.put(id, new Recent(e, entity.getEntityPos(), kind, now));
        if (hadMace && Zyk.cfg.macePopMode == 1) {
            add(Zyk.cfg.mace, e, entity.getEntityPos(), id, kind);
        } else {
            add(e, e, entity.getEntityPos(), id, kind);
        }
    }

    public static void maceAttack(Entity target) {
        maceTarget = target;
        maceTime = System.currentTimeMillis();
    }

    public static void maceSmash(Vec3d soundPos) {
        MinecraftClient mc = MinecraftClient.getInstance();
        long now = System.currentTimeMillis();
        if (maceTarget == null || mc.player == null || now - maceTime > 1500L) return;
        if (mc.player.getEntityPos().distanceTo(soundPos) > 24.0) return;
        int id = maceTarget.getId();
        Vec3d pos = maceTarget.getEntityPos();
        maceTarget = null;

        Recent hit = RECENT.get(id);
        if (hit != null && now - hit.time < SAME_HIT_MS && Zyk.cfg.macePopMode != 2) {
            // Der Totem-Pop/Kill hat schon seine eigene Farbe: kein lila Mace-Effekt drüber.
            if (Zyk.cfg.macePopMode == 1 && Zyk.cfg.mace.on) {
                ACTIVE.removeIf(a -> a.entityId == id && now - a.start < SAME_HIT_MS);
                add(Zyk.cfg.mace, hit.colors, hit.pos, id, hit.kind);
            }
            return;
        }
        if (Zyk.cfg.mace.on) add(Zyk.cfg.mace, Zyk.cfg.mace, pos, id, MACE);
    }

    public static void attacked(int id) {
        ATTACKED.put(id, System.currentTimeMillis());
    }

    public static boolean recentlyAttacked(int id) {
        Long t = ATTACKED.remove(id);
        return t != null && System.currentTimeMillis() - t < 5000L;
    }

    public static void tick() {
        long now = System.currentTimeMillis();
        ACTIVE.removeIf(a -> now - a.start > a.life);
        ATTACKED.values().removeIf(t -> now - t > 5000L);
        RECENT.values().removeIf(r -> now - r.time > SAME_HIT_MS);
    }

    public static void render(WorldRenderContext ctx) {
        if (ACTIVE.isEmpty() || ctx.consumers() == null || ctx.matrices() == null) return;
        Vec3d cam = MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
        VertexConsumer vc = ctx.consumers().getBuffer(RenderLayers.debugQuads());
        long now = System.currentTimeMillis();

        for (Active a : ACTIVE) {
            float t = MathHelper.clamp((now - a.start) / a.life, 0.0F, 1.0F);
            ctx.matrices().push();
            ctx.matrices().translate(a.pos.x - cam.x, a.pos.y - cam.y, a.pos.z - cam.z);
            Matrix4f m = ctx.matrices().peek().getPositionMatrix();
            int alpha = (int) (230.0F * a.alpha * (1.0F - t));
            int col = alpha << 24 | a.color;
            int core = a.shiny ? 0xFFFFFF : a.color;
            float minW = (float) a.pos.distanceTo(cam) * 0.004F;
            float grow = 1.0F - (1.0F - t) * (1.0F - t);
            switch (a.type) {
                case 1 -> vortex(vc, m, a, t, minW, col, core);
                case 2 -> comets(vc, m, a, t, minW, alpha, core);
                case 3 -> {
                    for (int i = 0; i < 3; i++) {
                        float r = (0.5F + 0.9F * grow - i * 0.12F) * a.size;
                        ring(vc, m, r, Math.max(minW, 0.035F * a.density), 0.2F + i * 0.75F * grow, col, core);
                    }
                }
                case 4 -> {
                    for (int i = 0; i < 7; i++) {
                        float y = ((i / 7.0F + t) % 1.0F) * 3.2F;
                        ring(vc, m, (0.75F - y * 0.12F) * a.size, Math.max(minW, 0.03F * a.density), y, col, core);
                    }
                }
                case 5 -> {
                    int n = Math.max(5, (int) (12.0F * a.density));
                    for (int i = 0; i < n; i++) {
                        float ang = i * (float) (Math.PI * 2) / n;
                        for (int j = 0; j < 5; j++) {
                            float r = (grow * 2.6F - j * 0.16F) * a.size;
                            if (r > 0.0F) {
                                dot(vc, m, MathHelper.cos(ang) * r, 1.0F, MathHelper.sin(ang) * r,
                                        Math.max(minW, 0.07F - j * 0.011F), col, core);
                            }
                        }
                    }
                }
                default -> {
                    float r = (0.3F + 2.2F * grow) * a.size;
                    ring(vc, m, r, Math.max(minW, 0.07F * a.density), 0.1F, col, core);
                    ring(vc, m, r * 0.65F, Math.max(minW, 0.04F * a.density), 0.9F, col, core);
                }
            }
            ctx.matrices().pop();
        }
    }

    private static void vortex(VertexConsumer vc, Matrix4f m, Active a, float t, float minW, int col, int core) {
        int n = Math.max(6, (int) (18.0F * a.density));
        for (int s = 0; s < 3; s++) {
            for (int i = 0; i < n; i++) {
                float f = (float) i / n;
                float ang = f * 7.0F + s * 2.094F + t * 9.0F;
                float r = (1.2F - f * 0.7F) * a.size;
                dot(vc, m, MathHelper.cos(ang) * r, f * 2.4F * t + 0.1F, MathHelper.sin(ang) * r, Math.max(minW, 0.06F), col, core);
            }
        }
    }

    private static void comets(VertexConsumer vc, Matrix4f m, Active a, float t, float minW, int alpha, int core) {
        int n = Math.max(3, (int) (9.0F * a.density));
        for (int i = 0; i < n; i++) {
            for (int tail = 0; tail < 6; tail++) {
                float p = Math.max(0.0F, t - tail * 0.035F);
                float ang = i * 2.399F + p * 2.0F;
                float r = p * 2.6F * a.size;
                float y = 1.0F + MathHelper.sin(p * 3.14F) * (0.6F + i % 3 * 0.4F);
                int c = alpha * (6 - tail) / 6 << 24 | a.color;
                dot(vc, m, MathHelper.cos(ang) * r, y, MathHelper.sin(ang) * r, Math.max(minW, 0.09F - tail * 0.011F), c, core);
            }
        }
    }

    private static void ring(VertexConsumer vc, Matrix4f m, float r, float w, float y, int col, int core) {
        int clear = col & 0xFFFFFF;
        int mid = col & 0xFF000000 | core;
        band(vc, m, Math.max(0.0F, r - 3.5F * w), Math.max(0.0F, r - w), y, clear, col);
        band(vc, m, Math.max(0.0F, r - w), r, y, col, mid);
        band(vc, m, r, r + w, y, mid, col);
        band(vc, m, r + w, r + 3.5F * w, y, col, clear);
    }

    private static void band(VertexConsumer vc, Matrix4f m, float r1, float r2, float y, int c1, int c2) {
        for (int i = 0; i < 64; i++) {
            float a = i * (float) (Math.PI * 2) / 64.0F;
            float b = (i + 1) * (float) (Math.PI * 2) / 64.0F;
            float ca = MathHelper.cos(a);
            float sa = MathHelper.sin(a);
            float cb = MathHelper.cos(b);
            float sb = MathHelper.sin(b);
            vc.vertex(m, ca * r1, y, sa * r1).color(c1);
            vc.vertex(m, cb * r1, y, sb * r1).color(c1);
            vc.vertex(m, cb * r2, y, sb * r2).color(c2);
            vc.vertex(m, ca * r2, y, sa * r2).color(c2);
        }
    }

    private static void dot(VertexConsumer vc, Matrix4f m, float x, float y, float z, float s, int col, int core) {
        int mid = col & 0xFF000000 | core;
        int edge = col & 0xFFFFFF | (col >>> 24) / 3 << 24;
        float g = s * 2.0F;
        float[][] axes = {{g, 0, 0, 0, g, 0}, {0, 0, g, 0, g, 0}, {g, 0, 0, 0, 0, g}};
        for (float[] p : axes) {
            for (int i = 0; i < 4; i++) {
                float c1 = i == 0 ? 1.0F : (i == 2 ? -1.0F : 0.0F);
                float s1 = i == 1 ? 1.0F : (i == 3 ? -1.0F : 0.0F);
                float c2 = -s1;
                vc.vertex(m, x, y, z).color(mid);
                vc.vertex(m, x + p[0] * c1 + p[3] * s1, y + p[1] * c1 + p[4] * s1, z + p[2] * c1 + p[5] * s1).color(edge);
                vc.vertex(m, x + p[0] * c2 + p[3] * c1, y + p[1] * c2 + p[4] * c1, z + p[2] * c2 + p[5] * c1).color(edge);
                vc.vertex(m, x, y, z).color(mid);
            }
        }
    }

    private record Recent(Config.Effect colors, Vec3d pos, int kind, long time) {
    }

    private record Active(Vec3d pos, int type, int color, boolean shiny, float size, float density, long start,
                          float life, float alpha, int entityId, int kind) {
    }
}

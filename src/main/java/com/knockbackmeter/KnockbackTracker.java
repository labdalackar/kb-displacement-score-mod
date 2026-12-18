package com.knockbackmeter;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;

/**
 * Measures how far an entity you hit gets pushed away (horizontal distance, in blocks).
 * Everything here is client side; no server mod needed.
 */
public final class KnockbackTracker {
    /** Give the server this many ticks to confirm the hit (target flashes red). */
    private static final int CONFIRM_TICKS = 10;
    /** Stop measuring after this many ticks no matter what (1.25 s). */
    private static final int MAX_TICKS = 25;
    private static final int MAX_HISTORY = 50;

    private static final Deque<double[]> HISTORY = new ArrayDeque<>(); // {distance, |angle|}
    private static Session session;

    private static final class Session {
        int entityId;
        Vec3 start;
        Vec3 last;
        // player's forward / right unit vectors on the XZ plane at hit time
        double fwdX, fwdZ, rightX, rightZ;
        int age;
        boolean confirmed;
        double maxDist, maxDx, maxDz;
    }

    private KnockbackTracker() {
    }

    public static void reset() {
        session = null;
        HISTORY.clear();
    }

    public static void clearAverage() {
        HISTORY.clear();
    }

    public static void onAttack(Player player, Entity target) {
        if (!KnockbackConfig.get().enabled || !(target instanceof LivingEntity)) {
            return;
        }
        Session s = new Session();
        s.entityId = target.getId();
        s.start = target.position();
        s.last = s.start;
        double yaw = Math.toRadians(player.getYRot());
        s.fwdX = -Math.sin(yaw);
        s.fwdZ = Math.cos(yaw);
        s.rightX = -Math.cos(yaw);
        s.rightZ = -Math.sin(yaw);
        session = s;
    }

    public static void tick(Minecraft mc) {
        Session s = session;
        if (s == null) {
            return;
        }
        if (mc.level == null || mc.player == null) {
            session = null;
            return;
        }

        Entity e = mc.level.getEntity(s.entityId);
        s.age++;

        if (e == null || e.isRemoved()) {
            // target died / left range: report what we have if the hit was real
            finish(mc, s);
            return;
        }

        if (e instanceof LivingEntity le && le.hurtTime > 0) {
            s.confirmed = true;
        }
        if (!s.confirmed && s.age >= CONFIRM_TICKS) {
            session = null; // missed / blocked / no damage -> no knockback to measure
            return;
        }

        Vec3 pos = e.position();
        double dx = pos.x - s.start.x;
        double dz = pos.z - s.start.z;
        double dist = Math.hypot(dx, dz);
        if (dist > s.maxDist) {
            s.maxDist = dist;
            s.maxDx = dx;
            s.maxDz = dz;
        }

        double speed = Math.hypot(pos.x - s.last.x, pos.z - s.last.z);
        s.last = pos;

        boolean settled = s.confirmed && s.age >= 6 && speed < 0.01 && e.onGround();
        if (settled || s.age >= MAX_TICKS) {
            finish(mc, s);
        }
    }

    private static void finish(Minecraft mc, Session s) {
        session = null;
        if (!s.confirmed || mc.player == null) {
            return;
        }

        KnockbackConfig cfg = KnockbackConfig.get();

        // signed angle: 0 = straight away from where you were looking, + = to your right
        double angle = 0;
        if (s.maxDist > 0.05) {
            double fwd = s.maxDx * s.fwdX + s.maxDz * s.fwdZ;
            double right = s.maxDx * s.rightX + s.maxDz * s.rightZ;
            angle = Math.toDegrees(Math.atan2(right, fwd));
        }

        HISTORY.addLast(new double[]{s.maxDist, Math.abs(angle)});
        while (HISTORY.size() > MAX_HISTORY) {
            HISTORY.removeFirst();
        }

        String fmt = "%." + cfg.decimals + "f";
        StringBuilder out = new StringBuilder("Knockback: ")
                .append(String.format(Locale.ROOT, fmt, s.maxDist)).append(" blocks");

        if (cfg.showAngle) {
            out.append(" | ").append(String.format(Locale.ROOT, "%.1f", Math.abs(angle))).append("\u00B0");
            if (Math.abs(angle) >= 0.5 && Math.abs(angle) <= 179.5) {
                out.append(angle > 0 ? " R" : " L");
            }
        }

        if (cfg.showAverage) {
            int n = Math.min(cfg.averageSamples, HISTORY.size());
            double sumDist = 0, sumAngle = 0;
            int i = 0;
            int skip = HISTORY.size() - n;
            for (double[] h : HISTORY) {
                if (i++ < skip) {
                    continue;
                }
                sumDist += h[0];
                sumAngle += h[1];
            }
            out.append(" | avg ").append(String.format(Locale.ROOT, fmt, sumDist / n));
            if (cfg.showAngle) {
                out.append(", ").append(String.format(Locale.ROOT, "%.1f", sumAngle / n)).append("\u00B0");
            }
            out.append(" (").append(n).append(")");
        }

        mc.player.displayClientMessage(Component.literal(out.toString()), !cfg.showInChat);
    }
}

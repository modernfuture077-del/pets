package pets;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/** Раз в тик запоминает движение игрока; при отрисовке значения сглаживаются. */
public final class Follower {
    public static boolean ready, visible, airborne, flying, gliding, sneaking;
    public static double x, y, z, px, py, pz;
    public static float yaw, pyaw, swing, pswing, amount, pamount, fall, age;

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null) {
            ready = false;
            return;
        }
        px = x; py = y; pz = z; pyaw = yaw; pswing = swing; pamount = amount;
        x = p.getX(); y = p.getY(); z = p.getZ(); yaw = p.bodyYaw;

        // Первый тик или телепорт: не тянем питомца через полмира
        if (!ready || (x - px) * (x - px) + (y - py) * (y - py) + (z - pz) * (z - pz) > 64) {
            px = x; py = y; pz = z; pyaw = yaw;
            ready = true;
        }

        float speed = (float) Math.hypot(x - px, z - pz);
        amount += (Math.min(speed * 4f, 1.3f) - amount) * 0.4f;
        swing += amount * 0.9f;
        fall = (float) (y - py);
        flying = p.getAbilities().flying;
        gliding = p.isGliding();
        airborne = !p.isOnGround();
        sneaking = p.isSneaking();
        visible = !p.isSpectator() && !p.isInvisible() && !p.isSleeping() && !p.hasVehicle();
        age++;
    }
}

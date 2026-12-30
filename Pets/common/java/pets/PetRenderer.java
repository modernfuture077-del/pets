package pets;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

/** Питомцы собраны из кубиков. Размеры в пикселях (1/16 блока), +Z вперёд, Y вверх. */
public final class PetRenderer {
    private static final int BLACK = 0x161616, WHITE = 0xF4F1EA;

    private static MatrixStack ms;
    private static VertexConsumer vc;

    public static void render(MatrixStack matrices, VertexConsumer consumer,
                              double camX, double camY, double camZ, float delta) {
        if (Config.pet == PetType.NONE || !Follower.ready || !Follower.visible) return;
        ms = matrices;
        vc = consumer;

        double x = lerp(Follower.px, Follower.x, delta);
        double y = lerp(Follower.py, Follower.y, delta);
        double z = lerp(Follower.pz, Follower.z, delta);
        float yaw = Follower.pyaw + wrap(Follower.yaw - Follower.pyaw) * delta;
        double rad = Math.toRadians(yaw);
        // Справа от игрока
        x += -Math.cos(rad) * 0.75;
        z += -Math.sin(rad) * 0.75;

        float age = Follower.age + delta;
        float swing = Follower.pswing + (Follower.swing - Follower.pswing) * delta;
        float amount = Follower.pamount + (Follower.amount - Follower.pamount) * delta;

        ms.push();
        ms.translate(x - camX, y - camY, z - camZ);
        ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
        float s = Config.size / 16f;
        ms.scale(s, s, s);

        float front, back;
        if (Follower.gliding) {            // элитры: лапки назад, тело вытянуто
            ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(25));
            front = -70; back = 70;
        } else if (Follower.flying) {      // полёт: парит и болтает лапками
            ms.translate(0, Math.sin(age * 0.2) * 1.2, 0);
            front = (float) Math.sin(age * 0.3) * 20; back = -front;
        } else if (Follower.airborne) {    // прыжок и падение
            boolean up = Follower.fall > 0;
            ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(up ? -15 : 12));
            front = up ? -45 : -60; back = up ? 45 : 60;
        } else {                           // ходьба и бег
            front = (float) Math.cos(swing * 0.9) * 50 * amount;
            back = -front;
            ms.translate(0, Math.abs(Math.sin(swing * 0.9)) * amount, 0);
        }
        if (Follower.sneaking && !Follower.airborne) ms.scale(1f, 0.8f, 1f);

        draw(Config.pet, Config.color(Config.pet), front, back, (float) Math.sin(age * 0.4) * 25);
        ms.pop();
    }

    private static void draw(PetType type, int c, float front, float back, float wag) {
        int dark = shade(c, 0.65f), light = mix(c, WHITE, 0.55f);
        switch (type) {
            case DOG -> {
                legs(c, 3, 4, 2, 5, front, back);
                box(-4, 5, -6, 8, 6, 12, c);
                box(-3.5f, 8, 5, 7, 6, 6, c);          // голова
                box(-2, 8, 11, 4, 3, 3, light);        // морда
                box(-1, 10, 14, 2, 1, 0.5f, BLACK);    // нос
                box(-4.5f, 10, 6, 1, 5, 3, dark);      // уши
                box(3.5f, 10, 6, 1, 5, 3, dark);
                eyes(2.2f, 11.5f, 11);
                tail(0, 10, -6, 1.6f, 6, 40, wag, dark);
            }
            case CAT -> {
                legs(c, 2.5f, 4, 1.8f, 5, front, back);
                box(-3, 5, -6, 6, 5, 12, c);
                box(-3.5f, 7, 5, 7, 5.5f, 5, c);
                box(-2, 7, 10, 4, 2, 1, light);
                box(-0.5f, 8.5f, 11, 1, 0.8f, 0.3f, 0xE8707A);
                box(-3.5f, 12.5f, 6, 2, 2, 1.5f, dark);
                box(1.5f, 12.5f, 6, 2, 2, 1.5f, dark);
                eyes(1.9f, 10, 10);
                box(-3.1f, 9, -3, 6.2f, 1.1f, 1.5f, dark);  // полоски
                box(-3.1f, 9, 1, 6.2f, 1.1f, 1.5f, dark);
                tail(0, 9, -6, 1.3f, 8, 55, wag, dark);
            }
            case PIG -> {
                legs(dark, 3, 4, 2.6f, 4, front, back);
                box(-4.5f, 4, -6.5f, 9, 8, 13, c);
                box(-4, 5, 6, 8, 7, 6, c);
                box(-2, 6, 12, 4, 3, 1.5f, dark);
                box(-1.4f, 7, 13.5f, 1, 1.2f, 0.2f, BLACK);
                box(0.4f, 7, 13.5f, 1, 1.2f, 0.2f, BLACK);
                box(-4, 12, 8, 2.5f, 2, 1.5f, dark);
                box(1.5f, 12, 8, 2.5f, 2, 1.5f, dark);
                eyes(2.6f, 9.5f, 12);
                tail(0, 10, -6.5f, 1, 3, 60, wag, dark);
            }
            case HORSE -> equine(c, dark, light, front, back, wag, 4);
            case DONKEY -> equine(c, dark, light, front, back, wag, 7);
            case TURTLE -> {
                int skin = mix(c, 0xD9E08A, 0.55f);
                legs(skin, 4.5f, 4.5f, 2.8f, 3, front * 0.6f, back * 0.6f);
                box(-5, 2.5f, -6, 10, 1.5f, 12, light);
                box(-6, 4, -7, 12, 2.5f, 14, dark);
                box(-5, 6.5f, -6, 10, 2.5f, 12, c);
                box(-3, 9, -4, 6, 1.5f, 8, dark);
                box(-2.5f, 3.5f, 7, 5, 4.5f, 5, skin);
                eyes(1.5f, 6, 12);
                tail(0, 4, -7, 1.5f, 2.5f, -10, wag * 0.4f, skin);
            }
            case GUINEA_PIG -> {
                legs(0xE9A6A0, 2.8f, 3.5f, 1.8f, 2, front, back);
                box(-4, 2, -6, 8, 7, 8, c);
                box(-4.1f, 1.9f, -3, 8.2f, 7.2f, 3, WHITE); // белый поясок
                box(-3.5f, 2.5f, 2, 7, 6.5f, 6, c);
                box(-1, 3, 8, 2, 5.5f, 0.3f, WHITE);
                box(-0.8f, 4.5f, 8.3f, 1.6f, 1, 0.3f, 0xE8707A);
                box(-4.5f, 8, 3, 2.5f, 1.5f, 2, dark);
                box(2, 8, 3, 2.5f, 1.5f, 2, dark);
                eyes(2.4f, 6.5f, 8);
            }
            default -> { }
        }
    }

    private static void equine(int c, int dark, int light, float front, float back, float wag, float ear) {
        legs(c, 2.5f, 5, 2, 8, front, back);
        box(-3.5f, 8, -7, 7, 6, 14, c);
        ms.push();                                  // шея и голова с наклоном вперёд
        ms.translate(0, 12, 5);
        ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(22));
        box(-2, -1, -1.5f, 4, 9, 4, c);
        box(-2.5f, 6, -1.5f, 5, 5, 7, c);
        box(-2.2f, 6, 5.5f, 4.4f, 3.5f, 2.5f, light);
        box(-2.5f, 11, -1, 1.5f, ear, 1.5f, dark);
        box(1, 11, -1, 1.5f, ear, 1.5f, dark);
        box(-0.6f, 0, -2.8f, 1.2f, 11, 1.4f, BLACK); // грива
        eyes(1.9f, 9, 5.5f);
        ms.pop();
        tail(0, 13, -7, 2, 8, 20, wag, ear > 5 ? dark : BLACK);
    }

    private static void legs(int color, float dx, float dz, float w, float h, float front, float back) {
        leg(-dx, h, dz, w, front, color);
        leg(dx, h, dz, w, -front, color);
        leg(-dx, h, -dz, w, back, color);
        leg(dx, h, -dz, w, -back, color);
    }

    private static void leg(float x, float h, float z, float w, float angle, int color) {
        ms.push();
        ms.translate(x, h, z);
        ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(angle));
        box(-w / 2, -h, -w / 2, w, h + 1, w, color);
        ms.pop();
    }

    private static void tail(float x, float y, float z, float w, float len, float lift, float wag, int color) {
        ms.push();
        ms.translate(x, y, z);
        ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(wag));
        ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(lift));
        box(-w / 2, -w / 2, -len, w, w, len, color);
        ms.pop();
    }

    private static void eyes(float dx, float y, float z) {
        box(-dx - 0.6f, y, z, 1.2f, 1.2f, 0.25f, BLACK);
        box(dx - 0.6f, y, z, 1.2f, 1.2f, 0.25f, BLACK);
    }

    private static void box(float x, float y, float z, float w, float h, float d, int rgb) {
        float X = x + w, Y = y + h, Z = z + d;
        quad(shade(rgb, 1.0f), x, Y, z, x, Y, Z, X, Y, Z, X, Y, z);   // верх
        quad(shade(rgb, 0.55f), x, y, z, X, y, z, X, y, Z, x, y, Z);  // низ
        quad(shade(rgb, 0.88f), x, y, Z, X, y, Z, X, Y, Z, x, Y, Z);  // перед
        quad(shade(rgb, 0.7f), x, y, z, x, Y, z, X, Y, z, X, y, z);   // зад
        quad(shade(rgb, 0.78f), x, y, z, x, y, Z, x, Y, Z, x, Y, z);  // бока
        quad(shade(rgb, 0.78f), X, y, z, X, Y, z, X, Y, Z, X, y, Z);
    }

    private static void quad(int rgb, float... v) {
        MatrixStack.Entry e = ms.peek();
        for (int i = 0; i < 12; i += 3) {
            vc.vertex(e, v[i], v[i + 1], v[i + 2])
              .color((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, 255);
        }
    }

    private static int shade(int c, float k) {
        return ((int) (((c >> 16) & 255) * k) << 16) | ((int) (((c >> 8) & 255) * k) << 8) | (int) ((c & 255) * k);
    }

    private static int mix(int a, int b, float t) {
        int r = shade(a, 1 - t), s = shade(b, t);
        return r + s;
    }

    private static double lerp(double a, double b, float t) {
        return a + (b - a) * t;
    }

    private static float wrap(float deg) {
        deg %= 360;
        if (deg > 180) deg -= 360;
        if (deg < -180) deg += 360;
        return deg;
    }
}

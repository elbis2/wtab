package com.hakan.wtap;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.PlayerInput;
import org.lwjgl.glfw.GLFW;

public final class WTap {
    private enum Mode { OTOMATIK, W_TAP, S_TAP, KAPALI }

    // Ayarlar (1 tick = 50 ms)
    private static final int W_TICKS = 1;          // W ne kadar birakilsin
    private static final int S_TICKS = 2;          // S ne kadar basilsin
    private static final int SPRINT_TICKS = 3;     // sonra kosuyu zorla baslat
    private static final double S_DISTANCE = 2.0;  // otomatikte bundan yakinsa S-tap

    private static Mode mode = Mode.OTOMATIK;
    private static boolean keyWasDown;
    private static boolean sTap;
    private static int tapLeft;
    private static int sprintLeft;

    public static void onAttack(Entity target) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mode == Mode.KAPALI || mc.player == null || tapLeft > 0) return;
        if (!(target instanceof LivingEntity) || !target.isAlive() || mc.player.isUsingItem()) return;

        sTap = mode == Mode.S_TAP || (mode == Mode.OTOMATIK
                && mc.player.squaredDistanceTo(target) < S_DISTANCE * S_DISTANCE);
        tapLeft = sTap ? S_TICKS : W_TICKS;
        sprintLeft = SPRINT_TICKS;
    }

    public static PlayerInput tick(PlayerInput in) {
        MinecraftClient mc = MinecraftClient.getInstance();

        // R tusu: modu degistir
        boolean down = mc.currentScreen == null
                && InputUtil.isKeyPressed(mc.getWindow(), GLFW.GLFW_KEY_R);
        if (down && !keyWasDown && mc.player != null) {
            mode = Mode.values()[(mode.ordinal() + 1) % Mode.values().length];
            tapLeft = sprintLeft = 0;
            mc.player.sendMessage(Text.literal("Tap modu: " + mode), true);
        }
        keyWasDown = down;

        // W basili degilse hareketine hic karisma
        if (!in.forward() || in.sneak()) {
            tapLeft = sprintLeft = 0;
            return in;
        }
        if (tapLeft > 0) {
            tapLeft--;
            return new PlayerInput(false, sTap, in.left(), in.right(), in.jump(), false, false);
        }
        if (sprintLeft > 0) {
            sprintLeft--;
            return new PlayerInput(true, in.backward(), in.left(), in.right(), in.jump(), false, true);
        }
        return in;
    }
}

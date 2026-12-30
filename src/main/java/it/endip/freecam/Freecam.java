package it.endip.freecam;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public class Freecam implements ClientModInitializer {
    // Velocità in blocchi per tick (20 tick = 1 secondo). 0.25 = 5 blocchi/s
    private static final double DEFAULT_SPEED = 0.25;
    private static final double MIN_SPEED = 0.05;
    private static final double MAX_SPEED = 3.0;

    private static boolean active;
    private static Vec3 velocity = Vec3.ZERO;
    private static double speed = DEFAULT_SPEED;
    private static Vec3 pos = Vec3.ZERO;
    private static Vec3 prevPos = Vec3.ZERO;
    private static float yaw;
    private static float pitch;
    private static CameraType oldCameraType;
    private static LocalPlayer owner;
    private static ClientLevel level;

    @Override
    public void onInitializeClient() {
        KeyMapping toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.endips_freecam.toggle", GLFW.GLFW_KEY_B, KeyMapping.Category.MISC));

        ClientTickEvents.START_CLIENT_TICK.register(mc -> {
            // Si disattiva se cambi mondo, muori/rinasci o esci
            if (active && (mc.player != owner || mc.level != level)) {
                disable(mc);
            }
            // Sicurezza: se qualcosa ti colpisce torni subito nel corpo
            if (active && mc.player.hurtTime > 0) {
                disable(mc);
            }
            while (toggle.consumeClick()) {
                if (active) disable(mc);
                else enable(mc);
            }
            if (active) {
                // Niente attacchi/interazioni mentre sei fuori dal corpo
                block(mc.options.keyAttack);
                block(mc.options.keyUse);
                block(mc.options.keyPickItem);
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(Freecam::move);
    }

    private static void block(KeyMapping key) {
        while (key.consumeClick()) {
            // scarta il click
        }
        key.setDown(false);
    }

    private static void enable(Minecraft mc) {
        if (mc.player == null || mc.level == null) return;
        owner = mc.player;
        level = mc.level;
        pos = prevPos = owner.getEyePosition();
        yaw = owner.getYRot();
        pitch = owner.getXRot();
        velocity = Vec3.ZERO;
        oldCameraType = mc.options.getCameraType();
        // Terza persona: nasconde la mano in prima persona
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        active = true;
        owner.sendOverlayMessage(Component.literal("Freecam attivata"));
    }

    private static void disable(Minecraft mc) {
        active = false;
        mc.options.setCameraType(oldCameraType);
        if (mc.player != null) {
            mc.player.sendOverlayMessage(Component.literal("Freecam disattivata"));
        }
        owner = null;
        level = null;
    }

    private static void move(Minecraft mc) {
        if (!active) return;
        prevPos = pos;
        if (mc.gui.screen() != null) {
            velocity = Vec3.ZERO;
            return;
        }

        Options o = mc.options;
        double forward = axis(o.keyUp, o.keyDown);
        double left = axis(o.keyLeft, o.keyRight);
        double up = axis(o.keyJump, o.keyShift);

        double rad = Math.toRadians(yaw);
        double x = -Math.sin(rad) * forward + Math.cos(rad) * left;
        double z = Math.cos(rad) * forward + Math.sin(rad) * left;

        Vec3 dir = new Vec3(x, up, z);
        double current = o.keySprint.isDown() ? speed * 2 : speed;
        Vec3 target = dir.lengthSqr() > 0 ? dir.normalize().scale(current) : Vec3.ZERO;
        // Accelerazione e frenata morbide
        velocity = velocity.lerp(target, 0.5);
        pos = pos.add(velocity);
    }

    private static double axis(KeyMapping positive, KeyMapping negative) {
        return (positive.isDown() ? 1 : 0) - (negative.isDown() ? 1 : 0);
    }

    public static boolean isActive() {
        return active;
    }

    public static void scroll(double amount) {
        if (amount == 0) return;
        speed = Mth.clamp(speed * (amount > 0 ? 1.25 : 0.8), MIN_SPEED, MAX_SPEED);
        owner.sendOverlayMessage(Component.literal(
                String.format("Velocità: %.1f blocchi/s", speed * 20)));
    }

    public static void turn(double dx, double dy) {
        yaw += (float) dx * 0.15F;
        pitch = Mth.clamp(pitch + (float) dy * 0.15F, -90.0F, 90.0F);
    }

    public static Vec3 position(float partialTicks) {
        return prevPos.lerp(pos, partialTicks);
    }

    public static float yaw() {
        return yaw;
    }

    public static float pitch() {
        return pitch;
    }
}

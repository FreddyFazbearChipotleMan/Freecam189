package com.yourname.freecam189;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.lwjgl.glfw.GLFW;

public class Freecam189 implements ClientModInitializer {

    private enum Mode { OFF, FREE, LOCKED }

    private static final double TICK = 0.05; // seconds

    public static final Settings SETTINGS = new Settings();

    private static Mode mode = Mode.OFF;
    private static ArmorStand camera;
    private static LocalPlayer owner;
    private static ClientInput savedInput;
    private static CameraType savedView;

    // camera eye position and velocity
    private static double x, y, z, vx, vy, vz;

    private static boolean holdSprint, holdAttack, holdUse;

    private static KeyMapping freeKey, lockKey, settingsKey, trackKey;

    @Override
    public void onInitializeClient() {
        SETTINGS.load();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("freecam189", "controls"));
        freeKey = register("free", GLFW.GLFW_KEY_P, category);
        lockKey = register("lock", GLFW.GLFW_KEY_L, category);
        settingsKey = register("settings", GLFW.GLFW_KEY_O, category);
        trackKey = register("track", GLFW.GLFW_KEY_K, category);

        ClientTickEvents.START_CLIENT_TICK.register(Freecam189::startTick);
        ClientTickEvents.END_CLIENT_TICK.register(Freecam189::endTick);
    }

    private static KeyMapping register(String name, int key, KeyMapping.Category category) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.freecam189." + name, InputConstants.Type.KEYSYM, key, category));
    }

    public static boolean isActive() {
        return mode != Mode.OFF;
    }

    public static boolean isFree() {
        return mode == Mode.FREE;
    }

    // ---- ticking ----

    private static void startTick(Minecraft mc) {
        checkStillValid(mc);
        if (mc.player == null) return;

        while (freeKey.consumeClick()) {
            if (mc.hasShiftDown()) {
                setMode(mc, mode == Mode.OFF ? Mode.FREE : Mode.OFF);
                swallow(freeKey, mc.options.keySocialInteractions);
            }
        }
        while (lockKey.consumeClick()) {
            // From normal view or free camera: lock. From locked: back to free camera.
            setMode(mc, mode == Mode.LOCKED ? Mode.FREE : Mode.LOCKED);
            swallow(lockKey, mc.options.keyAdvancements);
        }
        while (trackKey.consumeClick()) {
            SETTINGS.track = !SETTINGS.track;
            SETTINGS.save();
            message(mc, "Camera tracking: " + (SETTINGS.track ? "ON" : "OFF"));
        }
        while (settingsKey.consumeClick()) {
            mc.gui.setScreen(new SettingsScreen(SETTINGS));
        }

        if (mode == Mode.FREE && mc.gui.screen() == null) {
            if (holdSprint) mc.player.setSprinting(true);
            if (holdAttack) mc.options.keyAttack.setDown(true);
            if (holdUse) mc.options.keyUse.setDown(true);
        }
    }

    // Stop a vanilla screen on the same key from opening as well
    private static void swallow(KeyMapping ours, KeyMapping vanilla) {
        if (!ours.same(vanilla)) return;
        while (vanilla.consumeClick()) {
            // discard
        }
    }

    private static void endTick(Minecraft mc) {
        checkStillValid(mc);
        if (mode == Mode.OFF) return;

        if (mc.getCameraEntity() != camera) mc.setCameraEntity(camera);

        rememberPosition();
        move(mc);
        returnIfOutOfBounds(mc);
        if (SETTINGS.track) lookAtPlayer(mc);
        camera.setPos(x, y - camera.getEyeHeight(), z);
    }

    // Turn off after leaving the world, dying or changing dimension
    private static void checkStillValid(Minecraft mc) {
        if (mode != Mode.OFF && (mc.player == null || mc.player != owner
                || mc.level != camera.level() || mc.player.getHealth() <= 0)) {
            setMode(mc, Mode.OFF);
        }
    }

    // ---- switching modes ----

    private static void setMode(Minecraft mc, Mode newMode) {
        LocalPlayer player = mc.player;

        if (mode == Mode.OFF && newMode != Mode.OFF) {
            owner = player;
            savedInput = player.input;
            savedView = mc.options.getCameraType();
            mc.options.setCameraType(CameraType.FIRST_PERSON);

            x = player.getX();
            y = player.getEyeY();
            z = player.getZ();
            camera = new ArmorStand(mc.level, x, y, z);
            camera.setPos(x, y - camera.getEyeHeight(), z);
            rememberPosition();
            setRotation(player.getYRot(), player.getXRot());
            camera.yRotO = camera.yHeadRotO = player.getYRot();
            camera.xRotO = player.getXRot();
        }

        releaseHeld(mc);
        if (player != null && player == owner) {
            if (newMode == Mode.FREE) {
                if (mode != Mode.FREE) freezePlayer(mc);
            } else {
                player.input = savedInput;
            }
        }

        vx = vy = vz = 0;
        mode = newMode;
        mc.smartCull = newMode == Mode.OFF;

        if (newMode == Mode.OFF) {
            mc.options.setCameraType(savedView);
            if (player != null) mc.setCameraEntity(player);
            camera = null;
            owner = null;
            savedInput = null;
        } else {
            mc.setCameraEntity(camera);
        }

        message(mc, newMode == Mode.FREE ? "Free camera"
                : newMode == Mode.LOCKED ? "Camera locked, you control your character"
                : "Freecam off");
    }

    // Remember what the character was doing, and keep doing the parts that are switched on
    private static void freezePlayer(Minecraft mc) {
        Input now = mc.player.input.keyPresses;
        boolean walk = SETTINGS.keepWalk;

        holdSprint = SETTINGS.keepSprint && mc.player.isSprinting();
        holdAttack = SETTINGS.keepAttack && mc.options.keyAttack.isDown();
        holdUse = SETTINGS.keepUse && mc.options.keyUse.isDown();

        Input frozen = new Input(
                walk && now.forward(), walk && now.backward(),
                walk && now.left(), walk && now.right(),
                SETTINGS.keepJump && now.jump(),
                SETTINGS.keepSneak && now.shift(),
                holdSprint);
        Vec2 movement = walk ? mc.player.input.getMoveVector() : Vec2.ZERO;

        mc.player.input = new FrozenInput(frozen, movement);
    }

    private static class FrozenInput extends ClientInput {
        private final Input frozen;
        private final Vec2 movement;

        FrozenInput(Input frozen, Vec2 movement) {
            this.frozen = frozen;
            this.movement = movement;
            tick();
        }

        @Override
        public void tick() {
            this.keyPresses = frozen;
            this.moveVector = movement;
        }
    }

    private static void releaseHeld(Minecraft mc) {
        if (holdAttack) mc.options.keyAttack.setDown(false);
        if (holdUse) mc.options.keyUse.setDown(false);
        holdSprint = holdAttack = holdUse = false;
    }

    // ---- camera movement ----

    private static void rememberPosition() {
        camera.xo = camera.xOld = camera.getX();
        camera.yo = camera.yOld = camera.getY();
        camera.zo = camera.zOld = camera.getZ();
        camera.yRotO = camera.yHeadRotO = camera.getYRot();
        camera.xRotO = camera.getXRot();
    }

    private static void setRotation(float yaw, float pitch) {
        camera.setYRot(yaw);
        camera.yHeadRot = yaw;
        camera.setXRot(pitch);
    }

    // Mouse movement, passed on from EntityMixin
    public static void turnCamera(double yawInput, double pitchInput) {
        float yaw = (float) yawInput * 0.15F;
        float pitch = (float) pitchInput * 0.15F;
        setRotation(camera.getYRot() + yaw, Mth.clamp(camera.getXRot() + pitch, -90.0F, 90.0F));
        camera.yRotO += yaw;
        camera.yHeadRotO += yaw;
        camera.xRotO = Mth.clamp(camera.xRotO + pitch, -90.0F, 90.0F);
    }

    private static void move(Minecraft mc) {
        if (mode != Mode.FREE) return;

        double forward = 0, side = 0, up = 0;
        double speed = SETTINGS.speed;

        if (mc.gui.screen() == null) {
            if (mc.options.keyUp.isDown()) forward++;
            if (mc.options.keyDown.isDown()) forward--;
            if (mc.options.keyLeft.isDown()) side++;
            if (mc.options.keyRight.isDown()) side--;
            if (mc.options.keyJump.isDown()) up++;
            if (mc.options.keyShift.isDown()) up--;
            if (mc.options.keySprint.isDown()) speed *= 3;
        }

        double rad = Math.toRadians(camera.getYRot());
        double length = Math.max(1.0, Math.sqrt(forward * forward + side * side + up * up));
        double tx = (-Math.sin(rad) * forward + Math.cos(rad) * side) / length * speed;
        double tz = (Math.cos(rad) * forward + Math.sin(rad) * side) / length * speed;
        double ty = up / length * speed;

        double blend = SETTINGS.smoothing <= 0.001
                ? 1.0 : 1.0 - Math.exp(-TICK / SETTINGS.smoothing);
        vx += (tx - vx) * blend;
        vy += (ty - vy) * blend;
        vz += (tz - vz) * blend;

        x += vx * TICK;
        y += vy * TICK;
        z += vz * TICK;
    }

    // Out of bounds means further from you than the selected render distance
    private static void returnIfOutOfBounds(Minecraft mc) {
        double dx = x - mc.player.getX();
        double dy = y - mc.player.getY();
        double dz = z - mc.player.getZ();
        double limit = mc.options.renderDistance().get() * 16.0;
        if (dx * dx + dy * dy + dz * dz <= limit * limit) return;

        // Put the camera just behind and above you
        double rad = Math.toRadians(mc.player.getYRot());
        x = mc.player.getX() + Math.sin(rad) * 4.0;
        y = mc.player.getEyeY() + 1.5;
        z = mc.player.getZ() - Math.cos(rad) * 4.0;
        vx = vy = vz = 0;
        setRotation(mc.player.getYRot(), 20.0F);
        camera.setPos(x, y - camera.getEyeHeight(), z);
        rememberPosition(); // jump there, do not glide
    }

    private static void lookAtPlayer(Minecraft mc) {
        double dx = mc.player.getX() - x;
        double dy = mc.player.getEyeY() - y;
        double dz = mc.player.getZ() - z;
        double flat = Math.sqrt(dx * dx + dz * dz);
        if (flat * flat + dy * dy < 0.25) return;

        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
        // Turn the short way round
        yaw = camera.getYRot() + Mth.wrapDegrees(yaw - camera.getYRot());
        setRotation(yaw, (float) -Math.toDegrees(Math.atan2(dy, flat)));
    }

    // Mouse wheel, passed on from MouseHandlerMixin
    public static void scrollSpeed(double amount) {
        SETTINGS.speed *= amount > 0 ? 1.25 : 0.8;
        SETTINGS.save();
        message(Minecraft.getInstance(), String.format("Camera speed: %.1f blocks/s", SETTINGS.speed));
    }

    private static void message(Minecraft mc, String text) {
        if (mc.player != null) mc.player.sendOverlayMessage(Component.literal(text));
    }
}

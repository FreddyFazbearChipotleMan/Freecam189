package com.yourname.freecam189;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovementInput;
import net.minecraft.util.MovementInputFromOptions;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = "freecam189", name = "Freecam 1.8.9", version = "1.0", clientSideOnly = true)
public class Freecam189 {

    private static final int OFF = 0, FREE = 1, LOCKED = 2;

    private static final KeyBinding FREE_KEY =
            new KeyBinding("Free camera (hold Shift)", Keyboard.KEY_P, "Freecam 1.8.9");
    private static final KeyBinding LOCK_KEY =
            new KeyBinding("Lock / unlock camera", Keyboard.KEY_L, "Freecam 1.8.9");
    private static final KeyBinding SETTINGS_KEY =
            new KeyBinding("Freecam settings", Keyboard.KEY_O, "Freecam 1.8.9");

    private final Minecraft mc = Minecraft.getMinecraft();
    private final Settings settings = new Settings();

    private int mode = OFF;
    private EntityArmorStand camera;
    private Object owner;

    // camera eye position, rotation and velocity
    private double x, y, z, vx, vy, vz;
    private float yaw, pitch;
    private long lastTime;

    private boolean swapped;
    private float savedYaw, savedPitch, savedPrevYaw, savedPrevPitch;
    private int savedView;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        settings.load(new Configuration(event.getSuggestedConfigurationFile()));
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ClientRegistry.registerKeyBinding(FREE_KEY);
        ClientRegistry.registerKeyBinding(LOCK_KEY);
        ClientRegistry.registerKeyBinding(SETTINGS_KEY);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (mc.thePlayer == null || mc.currentScreen != null) return;

        boolean shift = Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)
                || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT);

        if (FREE_KEY.isPressed() && shift) {
            setMode(mode == OFF ? FREE : OFF);
        }
        if (LOCK_KEY.isPressed()) {
            // From normal view or free camera: lock. From locked: back to free camera.
            setMode(mode == LOCKED ? FREE : LOCKED);
        }
        if (SETTINGS_KEY.isPressed()) {
            mc.displayGuiScreen(new SettingsScreen(settings));
        }
    }

    private void setMode(int newMode) {
        if (mode == OFF && newMode != OFF) {
            camera = new EntityArmorStand(mc.theWorld);
            owner = mc.thePlayer;
            x = mc.thePlayer.posX;
            y = mc.thePlayer.posY + mc.thePlayer.getEyeHeight();
            z = mc.thePlayer.posZ;
            yaw = mc.thePlayer.rotationYaw;
            pitch = mc.thePlayer.rotationPitch;
            savedView = mc.gameSettings.thirdPersonView;
            mc.gameSettings.thirdPersonView = 0;
            lastTime = System.nanoTime();
        }

        vx = vy = vz = 0;
        mode = newMode;

        if (mc.thePlayer != null) {
            mc.thePlayer.movementInput = newMode == FREE
                    ? new MovementInput()
                    : new MovementInputFromOptions(mc.gameSettings);
        }

        if (newMode == OFF) {
            mc.gameSettings.thirdPersonView = savedView;
            camera = null;
            owner = null;
        }

        if (mc.thePlayer != null) {
            String text = newMode == FREE ? "Free camera"
                    : newMode == LOCKED ? "Camera locked, you control your character"
                    : "Freecam off";
            mc.thePlayer.addChatMessage(new ChatComponentText(text));
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        // Turn off after leaving the world, dying or changing dimension
        if (mode != OFF && (mc.thePlayer == null || mc.thePlayer != owner
                || mc.theWorld != camera.worldObj || mc.thePlayer.getHealth() <= 0)) {
            setMode(OFF);
        }
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            if (mode == OFF || mc.thePlayer == null || mc.thePlayer != owner) return;

            move();
            placeCamera();

            savedYaw = mc.thePlayer.rotationYaw;
            savedPitch = mc.thePlayer.rotationPitch;
            savedPrevYaw = mc.thePlayer.prevRotationYaw;
            savedPrevPitch = mc.thePlayer.prevRotationPitch;
            if (mode == FREE) {
                mc.thePlayer.rotationPitch = 0;
                mc.thePlayer.prevRotationPitch = 0;
            }

            mc.setRenderViewEntity(camera);
            swapped = true;
        } else if (swapped) {
            swapped = false;
            if (mc.thePlayer == null) return;

            if (mode == FREE) {
                // The mouse turned the player this frame: give that turn to the camera instead
                yaw += mc.thePlayer.rotationYaw - savedYaw;
                pitch = MathHelper.clamp_float(pitch + mc.thePlayer.rotationPitch, -90.0F, 90.0F);
                mc.thePlayer.rotationYaw = savedYaw;
                mc.thePlayer.rotationPitch = savedPitch;
                mc.thePlayer.prevRotationYaw = savedPrevYaw;
                mc.thePlayer.prevRotationPitch = savedPrevPitch;
            }
            mc.setRenderViewEntity(mc.thePlayer);
        }
    }

    private void move() {
        long now = System.nanoTime();
        double seconds = Math.min((now - lastTime) / 1.0E9, 0.05);
        lastTime = now;
        if (mode != FREE) return;

        double forward = 0, side = 0, up = 0;
        double speed = settings.speed;

        if (mc.currentScreen == null) {
            if (mc.gameSettings.keyBindForward.isKeyDown()) forward++;
            if (mc.gameSettings.keyBindBack.isKeyDown()) forward--;
            if (mc.gameSettings.keyBindLeft.isKeyDown()) side++;
            if (mc.gameSettings.keyBindRight.isKeyDown()) side--;
            if (mc.gameSettings.keyBindJump.isKeyDown()) up++;
            if (mc.gameSettings.keyBindSneak.isKeyDown()) up--;
            if (mc.gameSettings.keyBindSprint.isKeyDown()) speed *= 3;
        }

        double rad = Math.toRadians(yaw);
        double length = Math.max(1.0, Math.sqrt(forward * forward + side * side + up * up));
        double tx = (-Math.sin(rad) * forward + Math.cos(rad) * side) / length * speed;
        double tz = (Math.cos(rad) * forward + Math.sin(rad) * side) / length * speed;
        double ty = up / length * speed;

        double blend = settings.smoothing <= 0.001
                ? 1.0 : 1.0 - Math.exp(-seconds / settings.smoothing);
        vx += (tx - vx) * blend;
        vy += (ty - vy) * blend;
        vz += (tz - vz) * blend;

        x += vx * seconds;
        y += vy * seconds;
        z += vz * seconds;
    }

    private void placeCamera() {
        double feet = y - camera.getEyeHeight();
        camera.setPosition(x, feet, z);
        camera.prevPosX = camera.lastTickPosX = x;
        camera.prevPosY = camera.lastTickPosY = feet;
        camera.prevPosZ = camera.lastTickPosZ = z;
        camera.rotationYaw = camera.prevRotationYaw = yaw;
        camera.rotationPitch = camera.prevRotationPitch = pitch;
    }

    // Minecraft skips drawing your own character from another viewpoint, so draw it here
    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        if (!swapped || mc.thePlayer == null || mc.thePlayer.isInvisible()) return;

        mc.entityRenderer.enableLightmap();
        RenderHelper.enableStandardItemLighting();
        mc.getRenderManager().renderEntityStatic(mc.thePlayer, event.partialTicks, false);
        RenderHelper.disableStandardItemLighting();
        mc.entityRenderer.disableLightmap();
    }

    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (mode != FREE || mc.currentScreen != null) return;

        if (event.dwheel != 0) {
            settings.speed = settings.speed * (event.dwheel > 0 ? 1.25 : 0.8);
            settings.save();
            event.setCanceled(true);
            mc.thePlayer.addChatMessage(new ChatComponentText(
                    String.format("Camera speed: %.1f blocks/s", settings.speed)));
        } else if (event.button >= 0 && event.buttonstate) {
            // No attacking or placing while flying the camera
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onFov(EntityViewRenderEvent.FOVModifier event) {
        if (mode != OFF && settings.fov > 0) {
            event.setFOV((float) settings.fov);
        }
    }

    @SubscribeEvent
    public void onHand(RenderHandEvent event) {
        if (mode != OFF) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Pre event) {
        if (mode != OFF && event.type == RenderGameOverlayEvent.ElementType.CROSSHAIRS) {
            event.setCanceled(true);
        }
    }
}

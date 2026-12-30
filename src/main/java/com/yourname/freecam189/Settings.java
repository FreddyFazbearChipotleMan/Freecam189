package com.yourname.freecam189;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public class Settings {

    public double speed = 10.0;     // blocks per second
    public double smoothing = 0.15; // seconds, 0 = none
    public double fov = 0.0;        // 0 = use the game's FOV

    // Keep doing these while the free camera is on
    public boolean keepSneak = true;
    public boolean keepWalk, keepJump, keepSprint, keepAttack, keepUse;

    public boolean track;

    private final Path file = FabricLoader.getInstance().getConfigDir().resolve("freecam189.properties");

    public void load() {
        Properties p = new Properties();
        if (Files.exists(file)) {
            try (Reader in = Files.newBufferedReader(file)) {
                p.load(in);
            } catch (IOException | IllegalArgumentException e) {
                System.err.println("Freecam189: could not read settings: " + e);
            }
        }
        speed = number(p, "speed", speed);
        smoothing = number(p, "smoothing", smoothing);
        fov = number(p, "fov", fov);
        keepSneak = flag(p, "keepSneak", keepSneak);
        keepWalk = flag(p, "keepWalk", keepWalk);
        keepJump = flag(p, "keepJump", keepJump);
        keepSprint = flag(p, "keepSprint", keepSprint);
        keepAttack = flag(p, "keepAttack", keepAttack);
        keepUse = flag(p, "keepUse", keepUse);
        track = flag(p, "track", track);
        save();
    }

    public void save() {
        speed = Math.max(0.5, Math.min(100.0, speed));
        smoothing = Math.max(0.0, Math.min(1.0, smoothing));
        fov = fov <= 0 ? 0 : Math.max(10.0, Math.min(150.0, fov));

        Properties p = new Properties();
        p.setProperty("speed", Double.toString(speed));
        p.setProperty("smoothing", Double.toString(smoothing));
        p.setProperty("fov", Double.toString(fov));
        p.setProperty("keepSneak", Boolean.toString(keepSneak));
        p.setProperty("keepWalk", Boolean.toString(keepWalk));
        p.setProperty("keepJump", Boolean.toString(keepJump));
        p.setProperty("keepSprint", Boolean.toString(keepSprint));
        p.setProperty("keepAttack", Boolean.toString(keepAttack));
        p.setProperty("keepUse", Boolean.toString(keepUse));
        p.setProperty("track", Boolean.toString(track));
        try (Writer out = Files.newBufferedWriter(file)) {
            p.store(out, "Freecam189");
        } catch (IOException e) {
            System.err.println("Freecam189: could not save settings: " + e);
        }
    }

    private static double number(Properties p, String key, double fallback) {
        try {
            double value = Double.parseDouble(p.getProperty(key, ""));
            return Double.isFinite(value) ? value : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static boolean flag(Properties p, String key, boolean fallback) {
        String value = p.getProperty(key);
        return value == null ? fallback : Boolean.parseBoolean(value);
    }
}

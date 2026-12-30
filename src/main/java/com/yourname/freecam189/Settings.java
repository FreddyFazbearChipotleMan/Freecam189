package com.yourname.freecam189;

import net.minecraftforge.common.config.Configuration;

public class Settings {

    public double speed = 10.0;     // blocks per second
    public double smoothing = 0.15; // seconds, 0 = none
    public double fov = 0.0;        // 0 = use the game's FOV

    // Keep doing these while the free camera is on
    public boolean keepSneak = true;
    public boolean keepWalk, keepJump, keepSprint, keepAttack, keepUse;

    public boolean track;

    private Configuration config;

    public void load(Configuration file) {
        config = file;
        config.load();
        speed = config.get("camera", "speed", speed).getDouble();
        smoothing = config.get("camera", "smoothing", smoothing).getDouble();
        fov = config.get("camera", "fov", fov).getDouble();
        keepSneak = config.get("keep", "sneak", true).getBoolean();
        keepWalk = config.get("keep", "walk", false).getBoolean();
        keepJump = config.get("keep", "jump", false).getBoolean();
        keepSprint = config.get("keep", "sprint", false).getBoolean();
        keepAttack = config.get("keep", "attack", false).getBoolean();
        keepUse = config.get("keep", "use", false).getBoolean();
        track = config.get("camera", "track", false).getBoolean();
        save();
    }

    public void save() {
        speed = Math.max(0.5, Math.min(100.0, speed));
        smoothing = Math.max(0.0, Math.min(1.0, smoothing));
        fov = fov <= 0 ? 0 : Math.max(10.0, Math.min(150.0, fov));
        config.get("camera", "speed", 10.0).set(speed);
        config.get("camera", "smoothing", 0.15).set(smoothing);
        config.get("camera", "fov", 0.0).set(fov);
        config.get("keep", "sneak", true).set(keepSneak);
        config.get("keep", "walk", false).set(keepWalk);
        config.get("keep", "jump", false).set(keepJump);
        config.get("keep", "sprint", false).set(keepSprint);
        config.get("keep", "attack", false).set(keepAttack);
        config.get("keep", "use", false).set(keepUse);
        config.get("camera", "track", false).set(track);
        config.save();
    }
}

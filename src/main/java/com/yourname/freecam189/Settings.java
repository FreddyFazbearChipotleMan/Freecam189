package com.yourname.freecam189;

import net.minecraftforge.common.config.Configuration;

public class Settings {

    public double speed = 10.0;     // blocks per second
    public double smoothing = 0.15; // seconds, 0 = none
    public double fov = 0.0;        // 0 = use the game's FOV

    private Configuration config;

    public void load(Configuration file) {
        config = file;
        config.load();
        speed = config.get("camera", "speed", speed).getDouble();
        smoothing = config.get("camera", "smoothing", smoothing).getDouble();
        fov = config.get("camera", "fov", fov).getDouble();
        save();
    }

    public void save() {
        speed = Math.max(0.5, Math.min(100.0, speed));
        smoothing = Math.max(0.0, Math.min(1.0, smoothing));
        fov = fov <= 0 ? 0 : Math.max(10.0, Math.min(150.0, fov));
        config.get("camera", "speed", 10.0).set(speed);
        config.get("camera", "smoothing", 0.15).set(smoothing);
        config.get("camera", "fov", 0.0).set(fov);
        config.save();
    }
}

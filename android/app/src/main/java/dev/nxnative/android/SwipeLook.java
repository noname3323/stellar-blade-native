package dev.nxnative.android;

/** Relative drag velocity mapped to the game's right stick. No Android dependencies. */
final class SwipeLook {
    int pointer = -1;
    private float lastX, lastY;
    private long lastTime;
    float x, y;
    void begin(int id, float px, float py, long time) {
        pointer = id; lastX = px; lastY = py; lastTime = time; x = y = 0;
    }
    boolean move(int id, float px, float py, long time, float density, float sensitivity) {
        if (id != pointer || pointer < 0) return false;
        float dt = Math.max(8, Math.min(64, time - lastTime));
        float gain = Math.max(.25f, Math.min(3, sensitivity)) / (dt * Math.max(1, density) * 1.2f);
        x = (px - lastX) * gain; y = (py - lastY) * gain;
        float length = (float)Math.hypot(x, y);
        if (length > 1) { x /= length; y /= length; }
        lastX = px; lastY = py; lastTime = time;
        return true;
    }
    void centre() { x = y = 0; }
    void end() { pointer = -1; centre(); }
}

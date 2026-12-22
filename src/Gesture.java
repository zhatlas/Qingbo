package local.han.qingbo;

final class Gesture {
    static final int MIN_MS = 100, MAX_MS = 1000, STEP_MS = 10, DEFAULT_MS = 450;
    private static final int QUIET_MS = 500;
    private final int windowMs;
    private int base = -1;
    private long last = -1;

    Gesture(int windowMs) {
        this.windowMs = windowMs;
    }

    void reset() {
        base = -1;
        last = -1;
    }

    boolean change(int stream, int from, int to, long now, boolean normal) {
        if (stream != 3) return false;
        if (!normal || from <= 0 || to <= 0) {
            reset();
            return false;
        }
        if (from == to) return false;

        long interval = now - last;
        boolean toggle = base > 0 && interval >= 0 && interval <= windowMs
                && from == base + 1 && to == base;

        // A run of volume changes must not arm a gesture on its final upward step.
        base = (last < 0 || interval > QUIET_MS) && to == from + 1 ? from : -1;
        last = now;
        return toggle;
    }
}

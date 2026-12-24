package io.github.bakthtup.pomodoro;

/** The focus/break cycle as plain arithmetic, the same rule the page uses. */
final class Cycle {
    boolean focus;          // true while a focus phase is running
    long endAt;             // when the running phase ends (ms since 1970)
    final long focusMs;
    final long breakMs;

    Cycle(boolean focus, long endAt, long focusMs, long breakMs) {
        this.focus = focus;
        this.endAt = endAt;
        this.focusMs = focusMs;
        this.breakMs = breakMs;
    }

    /** Moves past every phase that has ended by {@code now}. Returns true if at least one did. */
    boolean advance(long now) {
        if (focusMs <= 0 || breakMs <= 0) return false;
        if (endAt > now) return false;
        // skip whole rounds at once if the device was off for a long time
        long round = focusMs + breakMs;
        endAt += ((now - endAt) / round) * round;
        while (endAt <= now) {
            focus = !focus;
            endAt += focus ? focusMs : breakMs;
        }
        return true;
    }
}

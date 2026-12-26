package app.abelwillems.extension.soundcloud.headsetseek;

/**
 * Calculations in milliseconds, without any Android code.
 */
final class SeekCalculator {

    /**
     * Seeking forward stops this long before the end, so the track ends by itself
     * and the app continues with the next track as usual.
     */
    static final long END_MARGIN_MILLISECONDS = 1000;

    private SeekCalculator() {
    }

    /**
     * @param duration Zero or less if unknown.
     */
    static boolean isLongEnough(long duration, long minimumDuration) {
        return duration > 0 && duration > minimumDuration;
    }

    /**
     * Position at this moment, from a position that was reported some time ago.
     */
    static long currentPosition(long position, long elapsedSinceUpdate, float speed, boolean isPlaying) {
        if (!isPlaying || elapsedSinceUpdate <= 0) return position;
        return position + (long) (elapsedSinceUpdate * (double) speed);
    }

    static long forwardTarget(long position, long duration, long amount) {
        final long last = Math.max(0, duration - END_MARGIN_MILLISECONDS);
        // Never move back if the track is already playing its last second.
        return Math.max(position, Math.min(position + amount, last));
    }

    static long backwardTarget(long position, long duration, long amount) {
        return Math.max(0, Math.min(position, duration) - amount);
    }
}

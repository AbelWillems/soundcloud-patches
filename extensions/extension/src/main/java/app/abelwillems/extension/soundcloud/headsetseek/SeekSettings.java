package app.abelwillems.extension.soundcloud.headsetseek;

/**
 * The only place that knows the values of the settings and where they come from.
 *
 * The patched_ methods are changed while patching to return the patch options.
 * A value outside its allowed range is replaced with the default value.
 */
public final class SeekSettings {

    public static final int SEEK_SECONDS_MIN = 5;
    public static final int SEEK_SECONDS_MAX = 300;
    public static final int SEEK_SECONDS_DEFAULT = 30;

    public static final int MINIMUM_TRACK_MINUTES_MIN = 0;
    public static final int MINIMUM_TRACK_MINUTES_MAX = 180;
    public static final int MINIMUM_TRACK_MINUTES_DEFAULT = 10;

    private static final long MILLISECONDS_PER_SECOND = 1000;
    private static final long MILLISECONDS_PER_MINUTE = 60 * MILLISECONDS_PER_SECOND;

    private SeekSettings() {
    }

    public static long getForwardMilliseconds() {
        return MILLISECONDS_PER_SECOND * valueOrDefault(patched_forwardSeconds(),
                SEEK_SECONDS_MIN, SEEK_SECONDS_MAX, SEEK_SECONDS_DEFAULT);
    }

    public static long getBackwardMilliseconds() {
        return MILLISECONDS_PER_SECOND * valueOrDefault(patched_backwardSeconds(),
                SEEK_SECONDS_MIN, SEEK_SECONDS_MAX, SEEK_SECONDS_DEFAULT);
    }

    /**
     * Only tracks longer than this are seeked. Zero means every track with a known length.
     */
    public static long getMinimumTrackMilliseconds() {
        return MILLISECONDS_PER_MINUTE * valueOrDefault(patched_minimumTrackMinutes(),
                MINIMUM_TRACK_MINUTES_MIN, MINIMUM_TRACK_MINUTES_MAX, MINIMUM_TRACK_MINUTES_DEFAULT);
    }

    static int valueOrDefault(int value, int min, int max, int defaultValue) {
        return value >= min && value <= max ? value : defaultValue;
    }

    /** Return value is changed by the patch. */
    private static int patched_forwardSeconds() {
        return SEEK_SECONDS_DEFAULT;
    }

    /** Return value is changed by the patch. */
    private static int patched_backwardSeconds() {
        return SEEK_SECONDS_DEFAULT;
    }

    /** Return value is changed by the patch. */
    private static int patched_minimumTrackMinutes() {
        return MINIMUM_TRACK_MINUTES_DEFAULT;
    }
}

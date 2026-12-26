package app.abelwillems.extension.soundcloud.headsetseek;

import android.content.Intent;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.KeyEvent;

import androidx.annotation.Nullable;

/**
 * Seeks when the next or previous media button of a headset is pressed during a long track.
 *
 * Only media buttons arrive here. The buttons in the app, the widget, and the system media
 * controls (Android 13+) do not use media button events.
 */
@SuppressWarnings("unused")
public final class HeadsetSeekPatch {

    private static final String LOG_TAG = "HeadsetSeek";

    /** Key SoundCloud uses for the track length in the extras of the playback state. */
    private static final String EXTRA_DURATION = "duration";

    /**
     * A press this soon after the last seek continues from the target of that seek,
     * because the app may not have reported its new position yet.
     */
    private static final long REPEATED_PRESS_MILLISECONDS = 1000;

    // Only used on the main thread, where the media session delivers its events.
    private static long lastSeekTarget;
    private static long lastSeekTime;
    private static long lastSeekDuration;

    private HeadsetSeekPatch() {
    }

    /**
     * Injection point.
     *
     * @return If the button was handled. If false, the app must handle the button as usual.
     */
    public static boolean onMediaButtonEvent(@Nullable Object mediaSession, @Nullable Intent intent) {
        try {
            if (!(mediaSession instanceof MediaSession) || intent == null) return false;

            KeyEvent event = intent.getParcelableExtra(Intent.EXTRA_KEY_EVENT);
            if (event == null || event.getAction() != KeyEvent.ACTION_DOWN) return false;

            final int keyCode = event.getKeyCode();
            final boolean forward = keyCode == KeyEvent.KEYCODE_MEDIA_NEXT;
            if (!forward && keyCode != KeyEvent.KEYCODE_MEDIA_PREVIOUS) return false;

            MediaSession session = (MediaSession) mediaSession;
            MediaController controller = session.getController();
            if (isNotificationButton(session, controller)) return false;

            PlaybackState state = controller.getPlaybackState();
            // The app does not allow seeking during ads.
            if (state == null || (state.getActions() & PlaybackState.ACTION_SEEK_TO) == 0) return false;

            final long duration = getDuration(state);
            if (!SeekCalculator.isLongEnough(duration, SeekSettings.getMinimumTrackMilliseconds())) {
                return false;
            }

            // Holding the button repeats the event. Seek once, and do not let the app skip either.
            if (event.getRepeatCount() == 0) {
                seek(controller, state, duration, forward);
            }
            return true;
        } catch (Exception ex) {
            Log.e(LOG_TAG, "onMediaButtonEvent failure", ex);
            return false;
        }
    }

    /**
     * Before Android 13 the notification buttons are media buttons that the app sends to itself.
     */
    private static boolean isNotificationButton(MediaSession session, MediaController controller) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                && Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                && controller.getPackageName().equals(session.getCurrentControllerInfo().getPackageName());
    }

    /**
     * @return Track length in milliseconds, or zero if unknown.
     */
    private static long getDuration(PlaybackState state) {
        Bundle extras = state.getExtras();
        if (extras == null) return 0;

        // The extras also hold classes of the app, which Android 12 and lower read all at once.
        extras.setClassLoader(HeadsetSeekPatch.class.getClassLoader());
        return extras.getLong(EXTRA_DURATION, 0);
    }

    private static void seek(MediaController controller, PlaybackState state, long duration, boolean forward) {
        final long now = SystemClock.elapsedRealtime();
        final boolean isRepeatedPress = lastSeekDuration == duration
                && now - lastSeekTime < REPEATED_PRESS_MILLISECONDS;

        final long position = SeekCalculator.currentPosition(
                isRepeatedPress ? lastSeekTarget : state.getPosition(),
                now - (isRepeatedPress ? lastSeekTime : state.getLastPositionUpdateTime()),
                state.getPlaybackSpeed(),
                state.getState() == PlaybackState.STATE_PLAYING);

        final long target = forward
                ? SeekCalculator.forwardTarget(position, duration, SeekSettings.getForwardMilliseconds())
                : SeekCalculator.backwardTarget(position, duration, SeekSettings.getBackwardMilliseconds());

        lastSeekTarget = target;
        lastSeekTime = now;
        lastSeekDuration = duration;

        // No seek is needed in the last second of the track.
        if (target != position) {
            controller.getTransportControls().seekTo(target);
        }
    }
}

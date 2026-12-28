package app.abelwillems.patches.soundcloud.headsetseek

import app.abelwillems.patches.soundcloud.shared.Constants.COMPATIBILITY_SOUNDCLOUD
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.intSliderOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.returnEarly

private const val EXTENSION_CLASS =
    "Lapp/abelwillems/extension/soundcloud/headsetseek/HeadsetSeekPatch;"

/** The androidx class that holds the media session. The classes for newer Android versions extend it. */
private const val SESSION_IMPL_CLASS =
    "Landroid/support/v4/media/session/MediaSessionCompat\$MediaSessionImplApi21;"

// Keep these in sync with SeekSettings in the extension.
private const val SEEK_SECONDS_MIN = 5
private const val SEEK_SECONDS_MAX = 300
private const val SEEK_SECONDS_DEFAULT = 30
private const val MINIMUM_TRACK_MINUTES_MIN = 0
private const val MINIMUM_TRACK_MINUTES_MAX = 180
private const val MINIMUM_TRACK_MINUTES_DEFAULT = 10

@Suppress("unused")
val headsetSeekPatch = patch(
    name = "Headset seek",
    description = "The next and previous buttons of a headset seek in long tracks, " +
            "instead of skipping to another track.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)

    extendWith("extensions/extension.mpe")

    val forwardSeconds by intSliderOption(
        key = "forwardSeconds",
        min = SEEK_SECONDS_MIN,
        max = SEEK_SECONDS_MAX,
        default = SEEK_SECONDS_DEFAULT,
        title = "Seconds forward",
        description = "How far the next button seeks forward."
    )

    val backwardSeconds by intSliderOption(
        key = "backwardSeconds",
        min = SEEK_SECONDS_MIN,
        max = SEEK_SECONDS_MAX,
        default = SEEK_SECONDS_DEFAULT,
        title = "Seconds backward",
        description = "How far the previous button seeks backward."
    )

    val minimumTrackMinutes by intSliderOption(
        key = "minimumTrackMinutes",
        min = MINIMUM_TRACK_MINUTES_MIN,
        max = MINIMUM_TRACK_MINUTES_MAX,
        default = MINIMUM_TRACK_MINUTES_DEFAULT,
        title = "Minimum track length in minutes",
        description = "Only tracks longer than this are seeked. 0 seeks in every track."
    )

    execute {
        mapOf(
            "patched_forwardSeconds" to (forwardSeconds ?: SEEK_SECONDS_DEFAULT),
            "patched_backwardSeconds" to (backwardSeconds ?: SEEK_SECONDS_DEFAULT),
            "patched_minimumTrackMinutes" to (minimumTrackMinutes ?: MINIMUM_TRACK_MINUTES_DEFAULT)
        ).forEach { (name, value) ->
            SeekSettingFingerprint(name).method.returnEarly(value)
        }

        val callbackClass = MediaButtonEventFingerprint.classDef
        val sessionImplField = callbackClass.fields.single { it.type == "Ljava/lang/ref/WeakReference;" }
        val sessionField = classDefBy(SESSION_IMPL_CLASS).fields.single {
            it.type == "Landroid/media/session/MediaSession;"
        }

        // The session is only accessible from the package of the androidx classes.
        val getMediaSessionMethod = callbackClass.addMethod(
            name = "patch_getMediaSession",
            returnType = "Ljava/lang/Object;",
            smali = """
                iget-object v0, p0, $sessionImplField
                invoke-virtual { v0 }, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;
                move-result-object v0
                instance-of v1, v0, $SESSION_IMPL_CLASS
                if-nez v1, :get_session
                const/4 v0, 0x0
                return-object v0
                :get_session
                check-cast v0, $SESSION_IMPL_CLASS
                iget-object v0, v0, $sessionField
                return-object v0
            """
        )

        // The player does not override this method, so other media sessions
        // in the app, such as the one of Google Cast, are not changed.
        val mediaButtonEventMethod = MediaButtonEventFingerprint.originalMethod
        PlayerSessionCallbackFingerprint.classDef.addMethod(
            name = mediaButtonEventMethod.name,
            returnType = "Z",
            parameters = listOf("Landroid/content/Intent;"),
            smali = """
                invoke-virtual { p0 }, $getMediaSessionMethod
                move-result-object v0
                invoke-static { v0, p1 }, $EXTENSION_CLASS->onMediaButtonEvent(Ljava/lang/Object;Landroid/content/Intent;)Z
                move-result v0
                if-nez v0, :handled
                invoke-super { p0, p1 }, $mediaButtonEventMethod
                move-result v0
                :handled
                return v0
            """
        )
    }
}

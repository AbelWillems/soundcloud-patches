package app.abelwillems.patches.soundcloud.headsetseek

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/** The media session callback of the player. */
internal object PlayerSessionCallbackFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/playback/players/playback/PlaybackManager\$MediaSessionCallback;",
    name = "onSkipToNext",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("onSkipToNext()")
    )
)

/** The androidx class that [PlayerSessionCallbackFingerprint] extends. */
internal object MediaSessionCompatCallbackFingerprint : Fingerprint(
    definingClass = "Landroid/support/v4/media/session/MediaSessionCompat\$Callback;",
    name = "onMediaButtonEvent",
    returnType = "Z",
    parameters = listOf("Landroid/content/Intent;")
)

internal class SeekSettingFingerprint(name: String) : Fingerprint(
    definingClass = "Lapp/abelwillems/extension/soundcloud/headsetseek/SeekSettings;",
    name = name,
    returnType = "I",
    parameters = listOf()
)

package app.abelwillems.patches.soundcloud.headsetseek

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

// Newer app versions obfuscate the members of these classes, but not the class names.
// Members are therefore found by their types and strings.

/** The skip to next method in the media session callback of the player. */
internal object PlayerSessionCallbackFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/playback/players/playback/PlaybackManager\$MediaSessionCallback;",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("onSkipToNext()")
    )
)

/** The media button method in the androidx class that [PlayerSessionCallbackFingerprint] extends. */
internal object MediaButtonEventFingerprint : Fingerprint(
    definingClass = "Landroid/support/v4/media/session/MediaSessionCompat\$Callback;",
    returnType = "Z",
    parameters = listOf("Landroid/content/Intent;")
)

internal class SeekSettingFingerprint(name: String) : Fingerprint(
    definingClass = "Lapp/abelwillems/extension/soundcloud/headsetseek/SeekSettings;",
    name = name,
    returnType = "I",
    parameters = listOf()
)

package app.abelwillems.patches.soundcloud.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_SOUNDCLOUD = Compatibility(
        name = "SoundCloud",
        packageName = "com.soundcloud.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF5500,
        signatures = setOf(
            "aff930d671fa0a57b8c41d1678cc2a8ea717075a74e346942a140afa441339d2"
        ),
        targets = listOf(
            AppTarget(version = "2026.12.03-release", minSdk = 32),
            AppTarget(version = "2026.08.26-release", minSdk = 32)
        )
    )
}

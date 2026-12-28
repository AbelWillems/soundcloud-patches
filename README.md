# 🧩 AbelWillems Patches

SoundCloud patches for use with Morphe. This project is not affiliated with Morphe or SoundCloud.

## ❓ About

Unofficial patches for the SoundCloud Android app. Based on the
[Morphe patches template](https://github.com/MorpheApp/morphe-patches-template).

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/AbelWillems/soundcloud-patches

<a href="https://morphe.software/add-source?github=AbelWillems/soundcloud-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.0-dev.2](https://github.com/AbelWillems/soundcloud-patches/releases/tag/v1.0.0-dev.2)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`dev`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**SoundCloud**](PATCHES.md#soundcloud-comsoundcloudandroid) | 1 | `2026.12.03-release`, `2026.08.26-release` | [`com.soundcloud.android`](https://play.google.com/store/apps/details?id=com.soundcloud.android) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

AbelWillems Patches are licensed under the [GNU General Public License v3.0](LICENSE)

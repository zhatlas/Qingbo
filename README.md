# Qingbo

[简体中文](README.zh-CN.md) · [Download APK](https://github.com/zhatlas/Qingbo/releases/latest) · [MIT License](LICENSE)

**No pause button on your steering wheel? Qingbo lets you pause and resume music and podcasts on Android head units using the steering wheel volume control.**

Mute a podcast to talk to a passenger and the episode keeps playing. With Qingbo, you can leave navigation on screen and keep your hands on the wheel.

**Turn the volume up one notch and back (5 → 6 → 5)** to pause. Repeat the gesture to pick up where you left off. The mute button still works as usual.

The default interval is 450 ms. Turn Qingbo off to adjust it from 100 to 1000 ms. No root, accessibility service, or internet access required.

Your head unit must deliver both volume changes separately in the background. If the system combines them, Qingbo may miss the gesture.

## Build

JDK 21 · Android SDK 35 · Build Tools 35.0.1 · `ANDROID_HOME` · OpenSSL · zip

Run `bash build.sh` to create `dist/qingbo.apk`. The first build generates a local signing key.

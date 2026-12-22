# 轻拨 · Qingbo

[下载 APK / Download](https://github.com/zhatlas/Qingbo/releases/latest) · [MIT](LICENSE)

听播客时，静音会让节目继续播放。轻拨让你用方向盘音量滚轮暂停和续播，不用伸手碰屏幕，原车静音键照常使用。

**上拨一格，再拨回原音量**（如 5 → 6 → 5）。默认间隔 450 毫秒，关闭轻拨后可调至 100–1000 毫秒。无需 Root、无障碍权限或联网。

适用于能在后台逐次接收媒体音量变化的 Android 车机。系统若合并这些通知，手势可能失效。

## English

Muting a podcast leaves it playing. Qingbo lets you pause and resume from the steering wheel while keeping the mute button intact.

**Turn the volume up one notch, then back** (5 → 6 → 5) within 450 ms. Turn Qingbo off to adjust the interval from 100 to 1000 ms. No root, accessibility service, or internet access required.

The head unit must deliver both volume changes in the background. Some Android systems combine them, which can prevent detection.

## 构建 / Build

JDK 21 · Android SDK 35 · Build Tools 35.0.1 · `ANDROID_HOME` · OpenSSL · zip

`bash build.sh` → `dist/qingbo.apk`（首次构建自动生成本地签名 / The first build generates a local signing key.）

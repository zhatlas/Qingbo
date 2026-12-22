# 轻拨 · Qingbo

**方向盘只有静音键，没有暂停键？轻拨让你用音量滚轮暂停和续播 Android 车机上的音乐与播客。**

[下载 APK / Download](https://github.com/zhatlas/Qingbo/releases/latest) · [MIT](LICENSE)

开车听播客时，想和乘客聊几句，按下静音键却会漏听一段。节目还在播放，要暂停就得伸手去点中控屏。

开启轻拨后，导航可以留在前台。**把音量滚轮上拨一格再拨回（5 → 6 → 5）** 就能暂停。聊完重复这个动作，从刚才停下的地方接着听。按下滚轮仍然可以静音。

回拨间隔默认 450 毫秒，关闭轻拨后可调至 100–1000 毫秒。无需 Root、无障碍权限或联网。车机须能向后台分别发送两次媒体音量变化通知，合并通知的系统可能无法识别手势。

## English

**No pause button on your steering wheel? Qingbo turns the volume wheel into a play/pause control for music and podcasts on Android head units.**

Mute a podcast to talk to a passenger and the episode keeps playing. With Qingbo, you can leave navigation on screen and keep your hands on the wheel.

**Roll the volume up one notch and back (5 → 6 → 5)** to pause. Repeat the gesture to pick up where you left off. Pressing the wheel still mutes the audio.

The default interval is 450 ms. Turn Qingbo off to adjust it from 100 to 1000 ms. No root, accessibility service, or internet access required. The head unit must deliver both volume changes separately in the background.

## 构建 / Build

JDK 21 · Android SDK 35 · Build Tools 35.0.1 · `ANDROID_HOME` · OpenSSL · zip

`bash build.sh` → `dist/qingbo.apk`（首次构建自动生成本地签名 / The first build generates a local signing key.）

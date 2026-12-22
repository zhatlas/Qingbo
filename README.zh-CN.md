# 轻拨 · Qingbo

[English](README.md) · [下载 APK](https://github.com/zhatlas/Qingbo/releases/latest) · [MIT 许可证](LICENSE)

**方向盘只有静音键，没有暂停键？轻拨让你用音量滚轮暂停和续播 Android 车机上的音乐与播客。**

开车听播客时，想和乘客聊几句，按下静音键后节目还在播放。轻拨让你把导航留在屏幕上，不用伸手去点中控屏。

**把音量滚轮上拨一格再拨回（5 → 6 → 5）** 就能暂停。聊完重复这个动作，从刚才停下的地方接着听。按下滚轮仍然可以静音。

回拨间隔默认 450 毫秒，关闭轻拨后可调至 100–1000 毫秒。无需 Root、无障碍权限或联网。

车机须能向后台分别发送两次媒体音量变化通知。如果系统合并通知，轻拨可能无法识别手势。

## 构建

JDK 21 · Android SDK 35 · Build Tools 35.0.1 · `ANDROID_HOME` · OpenSSL · zip

运行 `bash build.sh` 生成 `dist/qingbo.apk`。首次构建会自动生成本地签名密钥。

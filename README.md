# CosXive 中文版（Android）

这是一个轻量级 Android WebView 客户端：启动后直接打开 https://cosxive.net/trend，并尝试使用 Google 网页翻译将页面文字自动翻译为简体中文。网站内容、图片、视频及站内导航仍由 CosXive 提供。

## 功能
- 启动直接进入 CosXive Trend
- 自动尝试启用简体中文网页翻译
- 保留原网站的图片、视频和页面交互
- Android 返回键支持网页返回

## 重要说明
网页翻译由 Google 翻译组件提供，需要联网且取决于目标网站与翻译服务是否允许脚本运行。部分动态文字、图片内文字或翻译服务不可用时，可能仍显示英文；这不是对网站源代码的永久修改。

## 构建 APK
使用 Android Studio 打开此目录，等待 Gradle Sync 完成，然后选择 Build > Build Bundle(s) / APK(s) > Build APK(s)。

要求：Android SDK 35、JDK 17、Android Gradle Plugin 8.6.1、Kotlin Android 插件 2.0.21。

# 弱水四键降噪卡片

四键：普通模式 / 通透模式 / 风噪模式 / 降噪模式。

这个项目不是三星 Galaxy Wearable 原组件。它用 Android AppWidget 画卡片，用无障碍服务代点 ROSELINK 里的对应模式按钮。

## 构建

用 Android Studio 打开本目录，等待 Gradle 同步完成：

```text
Build > Build Bundle(s) / APK(s) > Build APK(s)
```

产物：

```text
app/build/outputs/apk/debug/app-debug.apk
```

要求 Android 8.0+，JDK 17，Android SDK 35。

## 安装

1. 手机安装 `app-debug.apk`。
2. 打开 app，点“打开无障碍设置”，启用“弱水四键降噪卡片”。
3. 回桌面，长按空白处，添加“弱水四键降噪卡片”小组件。
4. 先打开 ROSELINK，确认降噪页里的按钮文字。
5. 点卡片按钮测试。

## 按钮文字匹配

如果某个按钮点不到，编辑：

```text
app/src/main/java/com/littlecodesauce/rosawidget4/RosaAccessibilityService.kt
```

改 `keywordsFor(mode)` 里对应模式的关键词。把 ROSELINK 页面上实际显示的文字加进去即可。

## 限制

- 卡片高亮只表示最后一次点击结果。
- 它不读取耳机的实时 ANC 状态。
- ROSELINK 界面改版后，需要更新关键词。

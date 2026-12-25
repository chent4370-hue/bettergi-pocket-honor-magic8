# BetterGI Pocket · 荣耀 Magic8 适配版

> ## ⚠️ 原作者：babalae
> **官方仓库：[github.com/babalae/bettergi-pocket](https://github.com/babalae/bettergi-pocket)**
>
> 本项目基于作者 **babalae** 的官方 v1.0.2 源码做荣耀 Magic8（2760×1256）屏幕适配，非原作者发布，与原作者无关。
> 原作者的完整说明见 [`README-原作者说明.md`](README-原作者说明.md)。

## 下载

到本仓库的 [Releases](https://github.com/chent4370-hue/bettergi-pocket-honor-magic8/releases) 页面下载 `bettergi-pocket-honor-magic8-v3.19-debug.apk`（约 257 MB，仅 arm64）。

## 这版改了什么（相对官方 v1.0.2）

- **按钮落点**：新增机型参数表 `DeviceHudProfile.kt`。荣耀 Magic8（2760×1256）右锚按钮的真实右边距是 176，官方抄成了左侧的 106，导致四个按钮整体偏右；代入后落点误差 ≤21 px。
- **飞行识别**：官方 `PhoneHud.motionStatus()` 是空实现，飞起来还在按跳跃键，一按就收伞摔死。现在用按钮模板判断"冲刺/战技/跳跃都不在但攻击键还在 = 飞行"，空中不再乱按。
- **传送多选**：弹出多个选项时按目标类型（锚点/秘境/神像）选对图标。
- **悬浮窗**：日志保留 400 行，底部加「导出日志」「复制日志」。
- **转向速度、自动拾取**：官方原样，没动。

详细见 [`改动清单.md`](改动清单.md)，换手机的适配步骤见 [`适配指南.md`](适配指南.md)。


## 换机适配（别的手机用）

- 给手机主人看的极简步骤：[`换机适配-给人看的教程.md`](换机适配-给人看的教程.md)
- 给 AI 的适配提示词（整段复制发给 AI）：[`换机适配-给AI的提示词.md`](换机适配-给AI的提示词.md)

## 自己编译

源码为省体积删掉了 `app/src/main/assets/pathing/Map/`（198 MB），从 APK 里解出来放回原位即可：

```
unzip 包.apk 'assets/pathing/*'
```

环境：JDK 21、Android SDK platform 36.1、build-tools 35.0.0、NDK 28.2.13676358、CMake 3.22.1、Gradle 9.2.1，只编 arm64-v8a。

```
./gradlew :app:assembleDebug -PincludePathing=true
```

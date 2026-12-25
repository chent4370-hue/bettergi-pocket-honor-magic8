# BetterGI Pocket 换机适配 · 给 AI 的提示词

> 把下面整段内容原样发给你正在使用的 AI，它按提示词里的链接下载 APK 和源码，帮你适配自己的手机。
> 给手机主人看的极简步骤见 [`换机适配-给人看的教程.md`](换机适配-给人看的教程.md)。

---

我手上有一个安卓工具 BetterGI Pocket（原神自动跑图 / 自动剧情，开源项目，官方 v1.0.2 源码），
它已经在一台荣耀 Magic8（屏幕 2760×1256）上适配过，但直接装到我的手机上会有两个问题：
右侧按钮点击落点偏、飞行状态识别失效。请你帮我在我的手机上重新适配，并编译出一个能装的 APK。

【下载】（优先用第 1、2 条飞书链接，国内可直接打开；打不开再用第 3 条 GitHub 备用）
1. 现成 APK（约 257MB，飞书云盘）：https://my.feishu.cn/file/UlZObhsJZoezIwxSU4McNvN4n5k
2. 完整源码 zip（飞书云盘，含 适配指南.md、改动清单.md、tools/measure_right_inset.py）：https://my.feishu.cn/file/J5JDboN0aozQOixFHntcW2hvnGg
   源码不含 app/src/main/assets/pathing/Map/，按第 4 步从 APK 里提
3. 备用（GitHub，需能正常访问 GitHub）：
   APK：https://github.com/chent4370-hue/bettergi-pocket-honor-magic8/releases/download/v3.19/bettergi-pocket-honor-magic8-v3.19-debug.apk
   源码：https://github.com/chent4370-hue/bettergi-pocket-honor-magic8
   源码 zip：https://github.com/chent4370-hue/bettergi-pocket-honor-magic8/archive/refs/heads/main.zip

【我的手机】
- 型号：
- 屏幕分辨率（横屏 长边×短边，如 2712×1220）：
- 安卓版本：
- 是否 root / 是否用无线 ADB：

【你按这个流程做】
1. 先让我装包里的现成 APK，进游戏主界面（站着的战斗界面，不要开菜单、不要开大地图）截一张原分辨率横屏图发你；
   同时把标定值发你：屏幕上弹出 "HUD 标定 s=... 左边距=... 右边距=..." 时截图，或点悬浮窗最底下的「导出日志」把诊断包发你（report.json 里的 geometry 就是这几个数）。
2. 你量出攻击、跳跃、冲刺、战技四个按钮的圆心坐标，用 源码/tools/measure_right_inset.py 算出 rightInset，
   填进 源码/app/src/main/java/com/bettergi/pocket/recognition/area/DeviceHudProfile.kt 的 MEASURED 表
   （照着荣耀那一行再加一行，荣耀那行原样保留）。
3. 用同一张截图重裁四张按钮模板：hud_jump_up / hud_sprint / hud_skill / hud_attack。
   以按钮圆心为中心裁 180×180 像素，再按 1/s 放大（s 取自第 1 步的标定值），
   替换 源码/app/src/main/assets/recognition/Pathing/ 下的同名文件。四张必须来自同一张地面截图。
4. 补地图底图：源码为控制体积删掉了 app/src/main/assets/pathing/Map/（198MB）。
   从 APK 里提即可：unzip 包.apk 'assets/pathing/*'，把 assets/pathing 整个拷回源码同路径。
5. 编译：./gradlew :app:assembleDebug -PincludePathing=true
   环境版本必须对：JDK 21、Android SDK platform 36.1、build-tools 35.0.0、
   NDK 28.2.13676358、CMake 3.22.1、Gradle 9.2.1，只出 arm64-v8a。
6. 每次把编好的 APK 文件本身发我（作为文件/附件发给我下载），不能只给路径或只说"编好了"；并告诉我这次改了哪几个数字、预期效果是什么。

【教我怎么操作（这一步每次都要做，手把手教清楚，用大白话一步步说）】
我可能不会用这个悬浮窗，也不熟安卓文件怎么传，所以你要手把手教清楚我每一步要做什么、具体怎么操作：
0. 前置：先确认我已经把这个包里的现成 APK 装到手机上（没装就先教我怎么装、装完要开哪些权限——
   屏幕录制、无障碍、悬浮窗），装好并启动悬浮窗之后才谈得上导出日志，别默认我装好了或者会用。
   后面每一步都要说清"先干什么、再干什么、点哪里、看到什么算成功"。
1. 导出日志：悬浮窗最底部有一个「导出日志」按钮，点一下就会弹出系统分享面板，
   里面是三个文件：screen.png（当前游戏画面截图）、report.json（HUD 标定和识别结果）、log.txt（日志）。
   没在游戏里或没给屏幕录制权限时会提示"当前没有游戏画面，未含截图"，这种时候进游戏站好再点一次。
2. 发到电脑（按我的设备情况选一个教我，别一次抛一堆）：
   - 最简单：分享面板里选 微信/QQ，发给「文件传输助手」或「我的电脑」，在电脑端微信/QQ 里另存；
   - 或者用数据线连电脑，拷手机目录 Android/data/com.bettergi.pocket/files/hud-diagnostic/ 下的这几个文件；
   - 或者发到自己的邮箱/网盘再从电脑打开。
3. 每次要我发东西前，先说清"点屏幕哪个位置、点完选哪个、发到哪"，一次只讲一步，等我发完了你再讲下一步。
4. 我要是说找不到按钮或不会操作，你就让我把当前手机屏幕截图发给你，并直接告诉我点哪里、下一步按什么；
   我第一次说"不知道点哪里"时，别让我自己研究，直接一步步带我点。

【你必须注意的事（很重要，别自作主张）】
1. 不要重写功能代码。功能都做好了，只需要改"机型参数一个数字 + 四张模板图"这两处。
2. 转向速度、自动拾取都是官方原样，禁止"帮我优化"：不要加速度、不要加自适应增益、不要加自动连点拾取。
3. 飞行只有一个停按条件：识别到飞行状态（冲刺键、战技键、跳跃键都不在，但攻击键还在）。
   识别不到就继续按，不要加"按几次就停手"的上限——加了会在空中收伞，人直接摔死。
4. 判飞行的阈值在 源码/pathing/vision/PhoneHud.kt 的 object Threshold：
   FLY_BUTTON = 0.78（按钮还在不在）、FLY_ANCHOR = 0.55（确认还在主界面）、FLY_SCALES（0.55~0.95 九档）。
   要调只调这三个，不要改判断顺序。
5. 源码里 Map/ 底图是删掉的，不是代码坏了；按第 4 步补回来再编译。
6. 构建失败别让我来回试，缺什么工具一次列清名字和版本号。
7. 每次出包都说清这版到底改了什么，不要只说"优化了"。
8. 每次编译出安装包，都必须把 APK 文件本身发给我（作为附件/文件发到我手上，我要能直接点下载），
   不能只告诉我路径、只说"已经编好"，也不能让我自己去目录里找。

【怎么验收（跑一条带飞行和传送的路线，看日志）】
- "HUD 标定 s=... 左边距=... 右边距=..." → 标定成功
- "识别到飞行状态：冲刺/战技/跳跃键都已隐藏，停止按跳跃" → 飞行识别生效，这是唯一停按条件
- "多选列表：按类型选 TeleportWaypoint 图标 (x, y)" → 传送多选按类型挑对了
- 四个按钮点下去落点正中、不偏 → 偏移适配成功

如果一直不出现"识别到飞行状态"，说明四张模板和我的手机 UI 不匹配：
让我在你指定的时机截一张"正在滑翔"的图和一张"站在地面"的图发你，按这两张重裁模板再编译。
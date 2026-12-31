# Legion Game Filter

[**下载 Legion 游戏滤镜 2.0 APK**](https://github.com/qiu910880/LegionGameFilter/releases/download/v2.0/LegionGameFilter-2.0.apk)　·　[版本说明](https://github.com/qiu910880/LegionGameFilter/releases/tag/v2.0)　·　[源码](https://github.com/qiu910880/LegionGameFilter/tree/v2.0)

给拯救者 Y700 四代做的游戏滤镜开关，免 Root，使用 Shizuku 调用联想自带的游戏滤镜

想让画面更鲜艳，可以先试锐利，暗处看不清就试夜视，夜视会明显偏绿，看不惯可以随时切回原色

![Y700 横屏截图，右侧选中了锐利，当前全屏仍为原色](https://raw.githubusercontent.com/qiu910880/LegionGameFilter/v2.0/docs/preview.png)

图里右边的橙点表示正在预览，写着「生效中」的那一档才是屏幕当前用的滤镜

## 先看系统版本

目前只适配这一版国行固件，其他版本可以打开界面，但应用会拒绝写入

| 项目 | 已适配版本 |
| --- | --- |
| 机型 | 拯救者 Y700 四代，TB322FC |
| 系统 | Android 17，ZUI 18.5 |
| 固件 | TB322FC_CN_OPEN_USER_Q00041.1_A17_ZUXOS_2.5.10.031_ST_261126 |
| 权限 | [Shizuku](https://shizuku.rikka.app/zh-hans/guide/setup/) 调试模式，UID 2000 |

不需要 Root、悬浮窗或录屏权限

## 怎么用

- 点上方链接下载安装 APK，用无线调试或电脑启动 Shizuku
- 打开「Legion 游戏滤镜」，点「连接 Shizuku」并允许授权
- 在山景上左右滑动，或者点右边的缩略图选一档，按住山景可以对比当前画面
- 点「应用」后切到游戏，保留滤镜应用在后台
- 玩完回来点「恢复原色」，等原色旁边出现「生效中」再退出

**滤镜对整个屏幕生效**，回到桌面也会保留，不会跟着游戏自动开关

## 五档有什么区别

| 档位 | 画面变化 |
| --- | --- |
| 原色 | 清除游戏滤镜，保留系统本来的色彩模式 |
| 锐利 | 拉开颜色差异，暗部可能更黑 |
| 赛博朋克 | 蓝紫色更突出 |
| 水墨 | 彩度较低，接近灰阶 |
| 夜视 | 抬高黑位，画面偏绿，亮处可能丢细节 |

原色、锐利和夜视已在 Y700 上核对过系统矩阵，赛博朋克和水墨按固件资源制作了预览，尚未实测全屏效果

山景只是模拟图，已经开着一档滤镜时，预览还会受到当前屏幕颜色影响，点应用后系统会替换原来的档位

## 遇到问题

**提示其他调色正在生效**

先关掉护眼、降低亮色或游戏助手里的滤镜，再点右上角的连接状态，选「重新检测」

**退出后颜色没变回来**

重新启动 Shizuku，打开应用点「恢复原色」，如果服务仍然连不上，重启平板再检查

正常退出时应用会尝试恢复原色，后台进程异常结束时也有备用恢复逻辑，两者都依赖系统服务可用，建议玩完手动恢复

**更新系统后无法应用**

联想的显示接口会随固件变化，适配新版本前需要重新核对接口和预设编号，请保留版本检查

## 从源码安装

准备 JDK 17 或更高版本、Android SDK Platform 37 和 Build Tools 36，Windows 下建议把项目放在纯英文路径，避免 AIDL 编译报错

先下载 [2.0 源码压缩包](https://github.com/qiu910880/LegionGameFilter/archive/refs/tags/v2.0.zip) 并解压，主分支只放这份说明

用 Android Studio 打开解压后的项目目录，等 Gradle 同步完成后连接平板运行，或在根目录执行以下命令

Windows PowerShell

~~~powershell
.\gradlew.bat assembleDebug
adb install -r build/outputs/apk/debug/LegionGameFilter-debug.apk
~~~

macOS 或 Linux

~~~sh
sh gradlew assembleDebug
adb install -r build/outputs/apk/debug/LegionGameFilter-debug.apk
~~~

自行编译的调试包使用本机签名，如果与已安装的版本签名不同，Android 会拒绝覆盖安装

## 实现

[Main.kt](https://github.com/qiu910880/LegionGameFilter/blob/v2.0/src/main/java/dev/legion/filter/Main.kt) 负责选择、预览和授权，[Dusk.kt](https://github.com/qiu910880/LegionGameFilter/blob/v2.0/src/main/java/dev/legion/filter/Dusk.kt) 用 Canvas 画出山景

点应用后，[Worker.kt](https://github.com/qiu910880/LegionGameFilter/blob/v2.0/src/main/java/dev/legion/filter/Worker.kt) 在 Shizuku 的 UserService 里调用联想 DisplayManager 的游戏滤镜接口，再读取 SurfaceFlinger 的颜色矩阵，核对是否切到了选中的档位

接口只接收预设编号，不能单独调整饱和度、RGB 或 Gamma

## 许可

项目代码采用 [GPL-3.0-only](https://github.com/qiu910880/LegionGameFilter/blob/v2.0/LICENSE)，Gradle Wrapper 等第三方组件沿用各自的许可

个人项目，与联想官方无关

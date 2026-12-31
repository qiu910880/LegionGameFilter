# Legion Game Filter

[**下载 Legion 游戏滤镜 2.0 APK**](https://github.com/qiu910880/LegionGameFilter/releases/download/v2.0/LegionGameFilter-2.0.apk)　·　[版本说明](https://github.com/qiu910880/LegionGameFilter/releases/tag/v2.0)

给拯救者 Y700 四代做的游戏滤镜开关，免 Root，使用 Shizuku 调用联想自带的游戏滤镜

![Y700 横屏截图](https://raw.githubusercontent.com/qiu910880/LegionGameFilter/v2.0/docs/preview.png)


## 系统版本

目前只适配这一版国行固件，其他版本自行测试 OvO

| 项目 | 已适配版本 |
| --- | --- |
| 机型 | 拯救者 Y700 四代，TB322FC |
| 系统 | Android 17，ZUI 18.5 |
| 固件 | TB322FC_CN_OPEN_USER_Q00041.1_A17_ZUXOS_2.5.10.031_ST_261126 |
| 权限 | [Shizuku](https://shizuku.rikka.app/zh-hans/guide/setup/) 调试模式，UID 2000 |

不需要 Root、悬浮窗或录屏权限

## 怎么用

- 下载安装 APK，用无线调试或电脑启动 Shizuku
- 打开「Legion 游戏滤镜」，点「连接 Shizuku」并允许授权
- 在山景上左右滑动，或者点右边的缩略图选一档，按住山景可以对比当前画面
- 点「应用」后切到游戏，保留滤镜应用在后台
- 玩完回来点「恢复原色」，等原色旁边出现「生效中」再退出

**滤镜对整个屏幕生效**，回到桌面也会保留，不会跟着游戏自动开关

## 五档

| 档位 | 画面变化 |
| --- | --- |
| 原色 | 清除游戏滤镜，系统本来的色彩模式 |
| 锐利 | 拉开颜色差异，暗部可能更黑 |
| 赛博朋克 | 蓝紫色更突出 |
| 水墨 | 彩度较低，接近灰阶 |
| 夜视 | 抬高黑位，画面偏绿|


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

## 免责声明
本项目为个人开发的开源工具，与联想官方无关，仅供学习交流使用

本应用通过 Shizuku 调用系统原生显示接口，不修改游戏文件，不注入游戏进程

不同设备及系统版本可能存在兼容性问题，使用前请自行评估风险并遵守相关游戏的用户协议

因使用本工具产生的显示异常、系统故障、游戏账号处罚等问题，开发者在法律允许的范围内不承担责任

下载或使用即表示你已阅读并理解以上说明


个人项目，与联想官方无关

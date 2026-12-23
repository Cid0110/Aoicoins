# Aoicoins

一个使用 Kotlin + Jetpack Compose 编写的安卓原生记账应用，界面为绿色系的 Material 3 风格。

## 功能

- **账户管理**：现金、储蓄、电子、投资、信用等账户类型，支持添加账户、调整余额（自动生成余额校准记录）
- **日历记账**：按月查看每天收支，点击日期查看当日明细
- **交易管理**：新增/编辑/删除交易，支持多选批量删除、按分类/标签筛选、按日期或金额排序
- **分类与标签**：自定义分类与标签、图标选择
- **统计**：月度/年度收支柱状图（柱顶显示金额，一屏最多 6 个月，可左右滑动查看全年），分类占比、标签占比
- **名称历史**：新增交易输入名称时，自动匹配历史同名或名称包含输入内容的交易；点击即可回填账户、分类、标签和金额，同名记录取最近一次
- **数据备份**：JSON 格式导出/导入（通过系统文件选择器，无需存储权限），导入前会校验数据，校验通过才覆盖
- **全面屏适配**：状态栏、导航栏、输入法均做了避让

## 技术栈

- Kotlin 2.2.10 / Jetpack Compose / Material 3
- Android Gradle Plugin 9.4.1 / Gradle 9.6.0
- compileSdk / targetSdk 37，minSdk 26（Android 8.0 及以上）
- 数据保存在应用私有目录 `files/aoi_coins.json`，应用不申请网络、存储权限

## 构建

使用 Android Studio 打开项目，或使用命令行（需要 JDK 25 与 Android SDK 37）：

```bash
# Debug 包
./gradlew :app:assembleDebug

# Release 包
./gradlew :app:assembleRelease
```

### Release 签名

Release 签名信息从项目根目录的 `key.properties` 读取（该文件以及 keystore 均已加入 `.gitignore`，不会提交到仓库）：

```properties
storePassword=****
keyPassword=****
keyAlias=aoicoins
storeFile=keystore/aoicoins-release.jks
```

仓库不包含签名密钥；没有 `key.properties` 时，Release 构建会回退使用 debug 签名，方便他人克隆后直接构建。

## 下载安装

GitHub Releases 页面提供已签名的 APK：请在仓库的 **Releases** 中下载 `Aoicoins-v1.0.0.apk` 并安装（需要 Android 8.0+）。

## 隐私

所有记账数据仅保存在本机，不会上传到任何服务器；导入导出完全通过系统文件选择器完成。

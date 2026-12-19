# 售后库管 GarageManager
Android 8.0+ 单机离线应用，包名 cn.garage.jishou。当前基线 v2.1（versionCode 4）。本仓库仅保存源码、公开模型与许可、构建脚本、合成数据测试及维护说明，不备份手机账本。

维护入口：AGENTS.md；现场规则：BUSINESS.md；版本：CHANGELOG.md。

## macOS 构建
在仓库根目录准备以下未入库依赖（新克隆不能直接打包）：
- Corretto 17：amazon-corretto-17.jdk/Contents/Home；Android 35 平台 android-35/android.jar 和 Build Tools 35 放在 tools/android-15/。需 Python 3、zip。
- ZXing core 3.5.3 为 tools/qr.jar。解压 com.rmtheis:tess-two:9.1.0 的 classes.jar 到 tools/tess/classes.jar，jni 下各 ABI 目录复制到 build/native/lib/。确保 build/classes 与 build/test 已创建，正式打包前使用干净的编译输出目录。
- 本机单独安全保管原签名 garage-sign.p12 和 sign.pass，不得提交。运行 `bash build.sh`，覆盖升级前在手机上导出完整 ZIP；不要卸载旧版。

## 本地断言测试
使用 JDK 17，在 tools/json.jar 提供 org.json，另需上述 qr.jar。在 Bash 中运行：
```bash
mkdir -p build/test
javac -cp tools/json.jar:tools/qr.jar -d build/test garage/{Stock,Rules,Archive,Report,SheetImport}.java {Test,StockTest,PhotoTest,ProTest,ExchangeTest,Check}.java || exit 1
for t in Test StockTest PhotoTest ProTest ExchangeTest; do java -ea -cp build/test:tools/json.jar:tools/qr.jar cn.garage.jishou.$t || exit 1; done
java -ea -cp build/test:tools/json.jar Check
```
测试不替代安卓真机安装、相机和升级验证。第三方许可见 garage/assets/。

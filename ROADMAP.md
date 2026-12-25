# android-background-kit ROADMAP

## 当前阶段

首版源码已在 GitHub 开源。首个 Maven 版本为 `com.github.cybkw:android-background-kit:v0.2.0`，通过 JitPack 分发。详见[Gradle 接入](README.md#gradle-接入)和[兼容性说明](docs/analysis.md)。

## 最近完成

- 2026-12-25 16:43　完成本地性能与正确性专项，尚未发布。普通背景跳过无关帧动画和选择器，预计算状态键，复用描边裁剪区域、文字渐变和单次解析中的资源 ID。修复混合填充状态优先级、Ripple 帧动画启动、文字渐变残留与动态 RTL 切换。
- 2026-12-23 23:12　配置 Release AAR 和源码包的 Maven 发布，保留 Apache 2.0 许可证及上游署名，并补齐 Gradle 接入说明。
- 2026-12-23 18:15　完成独立库、示例、生成脚本、可选 Studio 插件、验收测试及许可说明。AndroidX 版本覆盖旧版 254 个属性和新增的 4 个渐变描边属性。

## 最近验证

- 2026-12-25 16:43　源码及 Release AAR 两种接入各通过 21 项 Robolectric 测试（含 1 项基准），Debug APK、Release AAR、生成文件检查通过。离线 Lint 0 错误、6 警告。示例渲染 PNG 与仓库图片 SHA-256 一致。javap 对照 v0.1.0 的 31 个控件、入口及相关类，公开签名无增减。
- 2026-12-25 16:42　JDK 17、Robolectric API 35，交替接入 v0.1.0 和本地 Release AAR，各运行 3 轮 `RenderCostTest`，每轮预热 3000 次，取 9 组各 1000 次的中位数，再取 3 轮中位数。纯色圆角 Builder 每次 38961 → 18864 ns、10128 → 1808 B，按压状态加描边 40580 → 23520 ns、11560 → 3368 B。耗时存在波动，仅反映宿主 JVM 构建开销。用相同 sample 测试源码分别依赖两版 AAR，运行 `./gradlew.bat -PkitSource=aar :sample:testDebugUnitTest --tests "*RenderCostTest*"`，查看测试 XML 中的 COST 输出。
- 2026-12-23 23:12　用隔离 Maven 仓库和独立 Android 工程验证 `v0.1.0`，11 项 Robolectric 测试及 Debug APK 构建通过。POM 含 AppCompat 和 ConstraintLayout，AAR 与源码包均含 `LICENSE` 和 `NOTICE`。仓库样例构建、Release AAR 和 Lint 通过，Lint 共 0 错误、10 警告。
- 2026-12-23 18:15　检查 Release AAR 的资源并通过 javap 比对 19 个 BL 控件和 4 个核心入口，旧版公开构造器和方法签名均可找到。没有对全部内部实现提供二进制兼容保证。
- 2026-12-23 18:14　Gradle 源码依赖和独立 Release AAR 两条路径均通过 11 项 Robolectric 测试与示例 Debug 构建。检查示例原生图形渲染。API 24、28、35 验证内边距，其余主要覆盖 API 35。Lint 共 0 错误、10 警告，涉及依赖和 target 版本、动态资源名及 KTX 建议。
- 2026-12-23 18:14　Studio 2026.2.2 的 AAR 查询通过 7 个控件的断言，独立编辑器 5 项测试覆盖原生控件、BL 控件、简写、部分输入、错误命名空间与选中插入。测试调用基本补全，未在用户日常 IDE 窗口验证自动弹窗时机。
- 2026-12-23 18:13　1.7.6 AAR 对照复现默认色和禁用状态两项断言失败。对应断言在新库均通过。

## 待验证

- API 21 真机、不同厂商系统、复杂宿主工厂及压缩构建。
- 其他 Android Studio 系列、用户自定义键位与实际工程索引环境。

# android-background-kit 项目规范

AndroidX 背景库，使用 Kotlin 和 Android XML，JDK 17，最低 API 21。

- library 维护控件、兼容 API、XML 解析和绘制。保留 com.noober.background 兼容入口，避免新旧库同时装配。
- sample 是离线验收应用。docs 记录设计、差异和迁移方式。
- 所有属性在 attrs.xml 定义。变更后运行 python tools/generate.py 同步控件属性分组。禁止手改生成文件。
- 不反射改写系统 LayoutInflater，不引入业务数据或机器配置。状态优先级、兼容 API、布局补全须有针对性验证。
- 运行 .\gradlew.bat :sample:testDebugUnitTest :sample:assembleDebug :library:assembleRelease lintDebug，另在 Android Studio 验证补全。

[手册](README.md) · [进度](ROADMAP.md) · [原库分析](docs/analysis.md)

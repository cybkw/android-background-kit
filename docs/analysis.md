# BackgroundLibrary 源码分析与迁移依据

## 比对范围

以 [1.7.6](https://github.com/JavaNoober/BackgroundLibrary/tree/957d8333f2b0ef509e07efcc427fe3c2516c9031) 的 `library` 为兼容基线。对照 [2.0.0](https://github.com/JavaNoober/BackgroundLibrary/tree/db8198dde96d35ecde9c7b34243eb620d70025eb) 的两个库模块、两套示例、资源、清单、混淆规则、Gradle 配置和编辑器模板。1.7.6 的 sources JAR 与 tag 中 45 个正式 Java 文件在统一换行和去掉首尾空白后逐一一致。

| 上游模块 | 1.7.6 | 2.0.0 | 用途及差异 |
| --- | ---: | ---: | --- |
| library 正式 Java | 45 | 46 | Support 依赖，包含 Flow、Layer 和 Const |
| libraryx 正式 Java | 42 | 43 | AndroidX 依赖，少上述三个类 |
| 两版各自的唯一 XML 属性数 | 254 | 258 | 新增渐变描边的起止色、中间色和角度 |

两个库大量重复。2.0.0 新增 StateColorListHelper、可选 RTL、渐变描边等，修正部分注入、颜色与文字渐变问题。XML 属性组仍沿用功能分组。app 展示 XML、代码构建、列表、Fragment 和数据绑定，androidx 提供另一套示例。示例与模板不能替代资源解析和渲染断言。

## 为什么 XML 能编译却没有对应候选

[上游属性表](https://github.com/JavaNoober/BackgroundLibrary/blob/1.7.6/library/src/main/res/values/attrs.xml) 将资源放在 background、background_press、background_selector、background_selector_pre_21、background_multi_selector、background_multi_selector_text、background_button_drawable、text_selector、bl_other、bl_anim、bl_text 中。AAPT 能链接这些 attr。运行时 Factory 也能按这 11 个分组读取。编辑器需要知道各控件可以使用哪些属性。

本次对照的 Studio 262 中，AttributeProcessingUtil 依次处理当前类和父类，按简单类名查询 getStyleableByName。框架类从 android 资源包查询。BLTextView 和 BLLinearLayout 等类没有对应分组，因此旧 AAR 中查不到其自定义属性。仓库根目录的 [BackgroundLibrary.xml](https://github.com/JavaNoober/BackgroundLibrary/blob/1.7.6/BackgroundLibrary.xml) 是 250 个 Live Templates，独立于 AAR。不能由此推断某台机器以前是否导入过模板或某次 IDE 升级是否移除了它们。

新库以 [attrs.xml](../library/src/main/res/values/attrs.xml) 保存格式和枚举，按控件生成 [completion.xml](../library/src/main/res/values/completion.xml)。运行时使用 BlStyle 索引，不为每个控件建立独立解析器。声明对应 [Android 自定义属性约定](https://developer.android.com/develop/ui/views/layout/custom-views/create-view)。原生 TextView 的框架资源无法由普通 AAR 改写，可选插件在 XML 名称位置提供补充候选。

## 代码路径与改写

| 上游代码 | 行为和风险 | 新库处理 |
| --- | --- | --- |
| BackgroundContentProvider、BLAutoInjectController、BLActivityLifecycleRegister、BackgroundLibrary | 启动时注册回调，注入工厂。1.7.6 强制替换时依赖 sCheckedField、mFactory、mFactory2，私有字段随版本变化 | 移除自动 Provider，BL 控件自行解析。普通控件显式调用 inject，已存在工厂时使用返回的副本 |
| BackgroundFactory、BL 系列、Const | 上游分别拦截系统控件和构造 BL 控件。普通路径获取 10 个 TypedArray，旧系统还多一个。宽泛 catch 会使错误表现为样式丢失 | 保留 19 个 BL 控件与构造方式。Style.read 读一张表，在 finally 回收。无属性时保留宿主样式 |
| GradientDrawableCreator、DrawableFactory、GradientStateDrawableCreator、SelectorPre21DrawableCreator | 大量重复状态分支，旧系统反射 mPadding | Renderer 复用形状，按需要创建渐变状态。API 29 以下通过 Drawable.getPadding 提供内边距，最低 API 21 |
| ColorStateCreator、StateColorListHelper、PressDrawableCreator、SelectorDrawableCreator、ButtonDrawableCreator | 状态命中顺序会影响复合状态，颜色值兼作缺省标记时白色或透明可能被误判 | States 显式排序，未设置与零分离。禁用态优先，再按压、勾选、选中、焦点等。CompoundButton 单独设置按钮图 |
| MultiSelector、MultiSelectorDrawableCreator、MultiTextColorSelectorColorCreator、ResourceUtils | 逗号分隔状态，最后一项为资源名或色值。动态资源名对资源压缩不透明 | 支持 1 到 6 项，按编号匹配。显式诊断无效状态及资源名。发布时保留字符串引用的资源 |
| AnimationDrawableCreator、TextViewFactory、TextViewGradientColor、三个 ICreate 或 IText 接口 | 15 帧和独立时长。文字宽度依赖布局 | 逐帧创建动画，文字渐变在布局变更时更新 |
| DrawableCreator、BLUsed、混淆规则 | Builder 单独维护一套绘制实现。反射调用和整包 keep 增大维护范围 | 65 个 Builder 公开构造器和方法签名比对一致，复用 Renderer。bl_function 仅支持 finish 或公开的无参 @BLUsed 方法 |

## 兼容性验收

使用相同布局、相同测试，在 Jetifier 开启的 1.7.6 与新库上分别运行。旧版在选中后禁用仍返回白色，声明的禁用色为 #606B65。另一例同时指定默认白色和透明按压色，旧版默认色为 0，新版为白色。这些是指定场景下的差异，不能推断所有应用的状态组合。

可在本地用原始 1.7.6 AAR 复跑两项对照。预期原版两项断言失败。旧版未定义的渐变描边测试资源仅在新库下参与编译。

```powershell
.\gradlew.bat "-PkitSource=legacy" "-Pandroid.enableJetifier=true" "-PlegacyAar=$legacyAar" :sample:testDebugUnitTest --tests "*GalleryTest.builderSupportsTransparentAndWhite" --tests "*GalleryTest.xmlStateTransitionsAndNativeInflation"
```

新库聚焦公开使用入口，未保留旧库自动注入开关、Provider、各内部 Creator、原始 R.styleable.background 等底层 API。自定义 Factory、主题覆盖、布局方向动态变化、缩减资源和多状态叠加需要按宿主复验。未声明所有 258 个属性的笛卡尔组合均与历史实现一致。

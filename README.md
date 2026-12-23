# Android Background Kit

在 Android XML 中定义背景、渐变、圆角、描边、选择器和文字颜色。Kotlin 实现，兼容 Java 调用，适用于 AndroidX、API 21 及以上。保留 BackgroundLibrary 的常用包名、BL 控件、`bl_*` 属性和 `DrawableCreator.Builder`。

<img src="docs/gallery.png" width="320" alt="示例展示渐变、选中与禁用、虚线描边及普通 TextView">

## Gradle 接入

在 Android 工程的 `settings.gradle.kts` 中，将 JitPack 添加到现有的 `dependencyResolutionManagement.repositories`：

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io") {
            content { includeGroup("com.github.cybkw") }
        }
    }
}
```

在使用该库的 Android 模块中添加依赖：

```kotlin
dependencies {
    implementation("com.github.cybkw:android-background-kit:v0.1.0")
}
```

Gradle 会一并解析 AppCompat 和 ConstraintLayout。迁移时先移除旧版 BackgroundLibrary 的 `library` 或 `libraryx`（含传递依赖），两者共享类名与资源名。

## 本地使用

使用 JDK 17、Android SDK 35。用 Android Studio 打开本目录，运行 `sample`。Gradle Wrapper 固定为 8.11.1。

```powershell
.\gradlew.bat :library:assembleRelease :sample:assembleDebug
```

同一工程可以使用 `implementation(project(":library"))`。另一个应用可以把 `library/build/outputs/aar/library-release.aar` 放到应用模块的 `libs/` 下，并声明依赖。直接使用 AAR 时需要自行提供传递依赖。

```kotlin
dependencies {
    implementation(files("libs/library-release.aar"))
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
}
```

多模块项目可把源码作为独立库模块接入，避免将本地 AAR 直接嵌入另一个要对外分发的 AAR。

## 写 XML

BL 控件可直接使用。下例的 `app` 是 `res-auto` 的别名。

```xml
<com.noober.background.view.BLTextView
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="48dp"
    android:clickable="true"
    android:gravity="center"
    android:text="Preview"
    android:textColor="#FFFFFF"
    app:bl_corners_radius="12dp"
    app:bl_solid_color="#16554C"
    app:bl_pressed_solid_color="#103A35"
    app:bl_unEnabled_solid_color="#83918E" />
```

查看[完整示例](sample/src/main/res/layout/gallery.xml)、[组合状态与动画](sample/src/debug/res/layout/edge_cases.xml)和[属性及枚举](library/src/main/res/values/attrs.xml)。线性渐变角度使用 45° 的整数倍。禁用颜色优先于按压和选中。需要镜像左右圆角、内边距或边线时，在加载布局前调用 `BackgroundLibrary.setRtlSupportEnabled(true)`。

## Android Studio 补全

1. 同步 Gradle，等索引完成。在 BL 控件内输入 `app:bl_`，用基本补全查看属性。AAR 已包含 26 组控件声明，文本和按钮专用属性按控件筛选。
2. 如果根元素声明 `xmlns:bl="http://schemas.android.com/apk/res-auto"`，完整属性写成 `bl:bl_solid_color`。[原生示例](sample/src/main/res/layout/native_example.xml)展示了这种写法。只给同一 URI 声明一个别名即可。
3. 需要给原生控件补全、或希望在仅声明 `app` 的布局中直接输入 `bl:` 时，使用[可选插件](studio-plugin/resources/META-INF/plugin.xml)。插件在选择后写入已有前缀并定位到引号内。若 IDE 关闭自动弹窗，可用基本补全快捷键主动触发。

插件针对 Studio 262 系列，运行 `studio-plugin/build.ps1 -Studio $Studio` 生成 `studio-plugin/build/background-kit-completion.jar`。如需启用，可通过 Settings → Plugins → Install Plugin from Disk 选择该 JAR，停用或卸载即可恢复。插件提供属性名补全，不负责渲染。库运行时不依赖插件。

## 普通 View 接入

BL 控件在构造时读取属性。普通控件需要接入工厂。新版没有全局 ContentProvider，也不会改写系统私有字段。已装配 Factory 的宿主应使用返回的 inflater，并验证与自身工厂的交互。

```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    val inflater = BackgroundLibrary.inject(this)
    super.onCreate(savedInstanceState)
    val binding = ActivityMainBinding.inflate(inflater)
    setContentView(binding.root)
}
```

自定义控件也可以在构造时直接调用 `BackgroundFactory.setViewBackground(context, attrs, this)`。对于 `bl_function`，除 Activity 的 `finish` 外仅接受标注 `@BLUsed` 的公开无参方法。使用动态资源名的多状态属性时，需为缩减资源的构建保留对应资源。

## Kotlin / Java Builder

```kotlin
import com.noober.background.drawable.DrawableCreator

val radiusPx = 12f * view.resources.displayMetrics.density
view.background = DrawableCreator.Builder()
    .setCornersRadius(radiusPx)
    .setSolidColor(0xFF16554C.toInt())
    .setPressedSolidColor(0xFF103A35.toInt(), 0xFF16554C.toInt())
    .build()
```

## 验证与维护

```powershell
python -B tools/generate.py --check
.\gradlew.bat :sample:testDebugUnitTest :sample:assembleDebug :library:assembleRelease lintDebug
.\gradlew.bat "-PkitSource=aar" :sample:testDebugUnitTest :sample:assembleDebug
.\tools\check-studio.ps1 -Studio $Studio
```

`$Studio` 指向本机 Android Studio 安装目录。最后一条命令使用该版本自带的 Android 资源解析器和编辑器测试框架，在隔离目录中验证 AAR 与插件。无需给日常 IDE 安装插件。修改属性表后用 Python 3.9+ 执行 `python tools/generate.py` 并重新构建插件。正常 Gradle 构建不需要 Python。

[上游分析与迁移差异](docs/analysis.md) · [进度与测试边界](ROADMAP.md)

## 许可

本项目是独立重写，沿用 [JavaNoober/BackgroundLibrary](https://github.com/JavaNoober/BackgroundLibrary) 的 XML 属性定义及兼容接口。详见 [Apache License 2.0](LICENSE) 和 [NOTICE](NOTICE)。

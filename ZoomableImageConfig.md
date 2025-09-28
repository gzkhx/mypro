# Telephoto 图片缩放配置说明

## 当前使用的库版本
- `me.saket.telephoto:zoomable-image-coil:0.11.2`
- `me.saket.telephoto:zoomable:0.11.2`

## 重要说明
**当前版本的 Telephoto 库不支持通过参数直接配置缩放倍数**。库使用内置的默认配置。

## 如何设置缩放参数

### 1. 基本设置方法

在 `MediaViewerScreen.kt` 的第253行，将：
```kotlin
val zoomableState = rememberZoomableImageState()
```

修改为：
```kotlin
val zoomableState = rememberZoomableImageState(
    zoomSpec = ZoomSpec(
        maxScale = 5f,        // 最大缩放倍数（默认通常是3f或5f）
        minScale = 1f,        // 最小缩放倍数（默认是1f）
        preventOverOrUnderZoom = false  // 是否允许超出范围的缩放
    )
)
```

### 2. 双击缩放行为设置

```kotlin
val zoomableState = rememberZoomableImageState(
    zoomSpec = ZoomSpec(
        maxScale = 8f,        // 设置最大缩放为8倍
        minScale = 0.5f,      // 设置最小缩放为0.5倍（允许缩小）
        doubleTapScale = 3f   // 双击时的缩放倍数（默认通常是2f或3f）
    )
)
```

### 3. 完整配置示例

```kotlin
val zoomableState = rememberZoomableImageState(
    zoomSpec = ZoomSpec(
        maxScale = 10f,                    // 最大10倍缩放
        minScale = 1f,                     // 最小1倍（原始大小）
        doubleTapScale = 4f,               // 双击缩放到4倍
        preventOverOrUnderZoom = true      // 防止超出缩放范围
    )
)
```

## 需要导入的包

确保在文件顶部添加：
```kotlin
import me.saket.telephoto.zoomable.ZoomSpec
```

## 推荐的缩放设置

根据不同使用场景的推荐设置：

### 普通图片查看
```kotlin
ZoomSpec(
    maxScale = 5f,
    minScale = 1f,
    doubleTapScale = 3f
)
```

### 高精度图片（如地图、图表）
```kotlin
ZoomSpec(
    maxScale = 10f,
    minScale = 1f,
    doubleTapScale = 5f
)
```

### 允许缩小查看的图片
```kotlin
ZoomSpec(
    maxScale = 8f,
    minScale = 0.5f,
    doubleTapScale = 3f
)
```

## 当前项目需要修改的位置

文件：`app/src/main/java/com/gzk/mypro/presentation/ui/screen/mediaviewer/MediaViewerScreen.kt`
行号：253

将现有的：
```kotlin
val zoomableState = rememberZoomableImageState()
```

替换为您需要的配置。

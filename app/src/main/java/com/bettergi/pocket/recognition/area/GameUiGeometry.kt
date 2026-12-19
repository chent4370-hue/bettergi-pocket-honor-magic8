package com.bettergi.pocket.recognition.area

import com.bettergi.pocket.recognition.IntRect
import com.bettergi.pocket.recognition.IntSize
import com.bettergi.pocket.recognition.SearchAnchorMode
import kotlin.math.abs

/** HUD 的安全边距和图标缩放独立于截图尺寸；游戏仍然可以渲染到挖孔下面。 */
data class GameUiGeometry(
    val frameSize: IntSize,
    val referenceSize: IntSize,
    val scale: Double,
    val leftInset: Double,
    val rightInset: Double,
) {
    fun mapping(width: Int, height: Int, reference: IntSize, rect: IntRect,
                anchor: SearchAnchorMode,
                rightInsetOverride: Double? = null): ReferenceRectMapping? {
        if (reference != referenceSize || width <= 0 || height <= 0) return null
        val ratio = width / frameSize.width.toDouble()
        // 支持识别用的 1920 宽缩放图；旋转、单应用共享尺寸变化后不得沿用旧标定。
        if (abs(height - frameSize.height * ratio) > 1.1) return null
        val rawScale = scale * ratio
        val (horizontal, vertical) = ReferenceSearch.resolveAnchor(anchor, rect, reference)
        // 手机版 HUD 的右锚按钮不是平板参考布局的等比缩放：实测本机右内缩 176，而标定只能量到左侧 106。
        // 只给输入层传入实测值，识别 ROI 仍用标定出来的 rightInset，避免把地图关闭键挪位。
        val right = rightInsetOverride ?: rightInset

        fun build(s: Double): ReferenceRectMapping {
            val x = when (horizontal) {
                ReferenceSearch.HorizontalAnchor.Left -> leftInset * ratio
                ReferenceSearch.HorizontalAnchor.Right -> width - right * ratio - reference.width * s
                ReferenceSearch.HorizontalAnchor.Center -> (width - reference.width * s + (leftInset - right) * ratio) / 2
            }
            val y = when (vertical) {
                ReferenceSearch.VerticalAnchor.Top -> 0.0
                ReferenceSearch.VerticalAnchor.Bottom -> height - reference.height * s
                ReferenceSearch.VerticalAnchor.Center -> (height - reference.height * s) / 2
            }
            return ReferenceRectMapping(s, x, y, ReferenceSearch.transformReferenceRect(rect, s, x, y))
        }

        // 21:9 超宽屏：参考画布 3040×1904 的 s 往往大于 高度比（本例 0.724 vs 0.66），
        // 底边锚点整体上移为负，但目标元素本身仍在屏内（摇杆、攻击按钮实测误差 ≤10px）。
        // 因此只在“这个矩形真的出界”时才退化成高度适配比例，避免把本来正确的下沿 HUD 缩错。
        val direct = build(rawScale)
        val t = direct.rect
        val outOfBounds = t.y < -2 || t.y + t.height > height + 2
        if (!outOfBounds || vertical == ReferenceSearch.VerticalAnchor.Top) return direct
        val fitScale = height / reference.height.toDouble()
        if (abs(fitScale - rawScale) < 1e-6) return direct
        return build(fitScale)
    }
}

/** 仅保留当前共享会话的标定，不持久化到另一台手机。发布不可变快照供识别与输入线程共用。 */
object GameUiCalibration {
    @Volatile var current: GameUiGeometry? = null
        internal set

    fun clear() { current = null }
}

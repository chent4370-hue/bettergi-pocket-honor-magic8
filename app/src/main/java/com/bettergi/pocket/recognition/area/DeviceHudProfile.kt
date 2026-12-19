package com.bettergi.pocket.recognition.area

import com.bettergi.pocket.recognition.IntSize

/**
 * 手机版 HUD 与平板参考布局（3040×1904）不是等比缩放关系，右锚战斗按钮的边距
 * 比左侧大得多，标定时又只有左侧有模板（MainPaimon），于是官方实现把右边距
 * 直接复制成左侧，所有右锚按钮整体往右偏约 70 px（≈2/3 个判定半径）。
 *
 * 这里按「实测机型」给出右锚按钮应使用的右边距，只作用于输入层的按钮落点。
 * 数值由截图逐按钮量圆心得到：攻击 2213、跳跃 2416、冲刺 2419、战技 1996，
 * 反解出右侧边距约 176 px（帧宽 2760）；代入后四个按钮误差都在 8 px 内。
 */
object DeviceHudProfile {
    /** 实测机型：HONOR BKQ-AN00，录屏帧 2760×1256（19.7:9）。 */
    private val MEASURED = listOf(
        Entry(width = 2760, height = 1256, buttonRightInset = 176.0),
    )

    private data class Entry(val width: Int, val height: Int, val buttonRightInset: Double)

    /**
     * @return 该帧尺寸下右锚按钮应使用的右边距；未收录的机型返回 null，沿用标定值。
     * 帧宽不同（例如以 1920 宽缩放图运行时）按宽度等比换算。
     */
    fun buttonRightInset(frame: IntSize): Double? {
        val entry = MEASURED.firstOrNull { it.width == frame.width && it.height == frame.height }
            ?: MEASURED.firstOrNull {
                // 允许同一比例的分辨率变体（如录屏缩放档），按宽度换算
                kotlin.math.abs(it.width.toDouble() / it.height - frame.width.toDouble() / frame.height) < 0.01
            }
            ?: return null
        return entry.buttonRightInset * frame.width / entry.width.toDouble()
    }
}

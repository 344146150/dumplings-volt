package com.silviticas.dumplings.ui.style

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * 纵向列表的长按拖拽排序状态。
 *
 * 只维护「谁在被拖、拖了多远」，不持有列表本身：位次的计算与搬迁交给调用方，
 * 因为每个列表的"一个位置有多高"不一样（站点图标 61dp、账户行 54dp、卡片则是量出来的）。
 *
 * 位移是按 [slotHeightPx] 取整算的：拖过半格就换位，所以手感是"抽一格、其余格子让开"，
 * 而不是跟手自由浮动。
 */
@Stable
class DragReorderState {

    /** 正在拖的原始下标，-1 表示没在拖 */
    var fromIndex by mutableIntStateOf(-1)
        private set

    /** 手指相对按下点的累计纵向位移（px） */
    var dragOffset by mutableFloatStateOf(0f)
        private set

    /** 一格的高度（px）。等高列表由调用方预设，等高不确定的（卡片）在按下的瞬间量出来 */
    var slotHeightPx by mutableFloatStateOf(0f)
        private set

    // 预设过槽高的列表（图标、行）不要被"量到的高度"覆盖；卡片列表则每次按下重新量
    private var fixedSlotHeight = false

    /** 等高列表在组合时调一次；此后再拖也不会被实测值覆盖 */
    fun presetSlot(heightPx: Float) {
        slotHeightPx = heightPx
        fixedSlotHeight = true
    }

    private var movedEnough = false

    /** 松手后要落到的下标 */
    var onMove: (from: Int, to: Int) -> Unit = { _, _ -> }

    val isDragging: Boolean get() = fromIndex >= 0

    fun targetIndex(count: Int): Int {
        if (fromIndex < 0 || slotHeightPx <= 0f) return fromIndex
        val steps = (dragOffset / slotHeightPx).roundToInt()
        return (fromIndex + steps).coerceIn(0, (count - 1).coerceAtLeast(0))
    }

    fun start(index: Int, heightPx: Float) {
        fromIndex = index
        dragOffset = 0f
        // 预设过槽高（等高列表）就不动它；没预设的（卡片）用按下时量到的高度
        if (!fixedSlotHeight && heightPx > 0f) slotHeightPx = heightPx
        movedEnough = false
    }

    fun drag(deltaY: Float) {
        dragOffset += deltaY
        if (abs(dragOffset) > 6f) movedEnough = true
    }

    /** 松手。返回 true 表示这次手势真的拖动过（用于区分"长按但没动"） */
    fun end(count: Int): Boolean {
        val from = fromIndex
        val to = if (from >= 0) targetIndex(count) else from
        fromIndex = -1
        dragOffset = 0f
        val moved = movedEnough
        movedEnough = false
        if (moved && from >= 0 && to != from) onMove(from, to)
        return moved
    }

    fun cancel() {
        fromIndex = -1
        dragOffset = 0f
        movedEnough = false
    }

    /**
     * 非拖拽项的让位位移：被跨过的那一段整体挪一格。
     *
     * 向下拖时它上方的项往上补，向上拖时它下方的项往下补，中间没有渐变——
     * 配合 spring 就是"被顶开"的观感。
     */
    fun shiftFor(index: Int, count: Int): Float {
        if (fromIndex < 0) return 0f
        val to = targetIndex(count)
        return when {
            fromIndex < to && index in (fromIndex + 1)..to -> -slotHeightPx
            to < fromIndex && index in to until fromIndex -> slotHeightPx
            else -> 0f
        }
    }
}

/**
 * 记住一个拖拽状态，并把回调换成最新的那份。
 *
 * 直接 `remember { DragReorderState(onMove) }` 会把第一次组合时的 lambda 焊死，
 * 列表数据一变就操作到旧的集合上。
 */
@Composable
fun rememberDragReorderState(onMove: (from: Int, to: Int) -> Unit): DragReorderState {
    val state = remember { DragReorderState() }
    state.onMove = onMove
    return state
}

/**
 * 给列表项挂上"长按可拖"。
 *
 * - 按下 500ms 进入拖拽：放大 1.03 倍 + 抬升阴影，松手落位
 * - [onLongPressWithoutDrag] 给"长按但没拖"留的出口（左侧栏的站点管理菜单还要靠它）
 * - [enabled] 为 false 时完全不拦手势，点击/滑动照常
 *
 * 这里刻意用 `@Composable` 的修饰符工厂而不是 `Modifier.composed {}`：
 * composed 会为**每一个列表项**单独开一个子组合，账号页几百张卡就是几百个子组合，
 * 进出页面时这些子组合要一起重建，正是点击后那一下卡顿的来源。
 */
@Composable
fun Modifier.dragReorder(
    state: DragReorderState,
    index: Int,
    count: Int,
    shape: Shape,
    enabled: Boolean = true,
    onLongPressWithoutDrag: (() -> Unit)? = null
): Modifier {
    val dragging = state.fromIndex == index
    // 让位动画：阻尼偏高一点，避免两条卡片来回荡
    val shift by animateFloatAsState(
        targetValue = state.shiftFor(index, count),
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 480f),
        label = "reorderShift"
    )
    var ownHeightPx by remember { mutableFloatStateOf(0f) }

    return this
        .onSizeChanged { ownHeightPx = it.height.toFloat() }
        .zIndex(if (dragging) 10f else 0f)
        .graphicsLayer {
            translationY = if (dragging) state.dragOffset else shift
            val scale = if (dragging) 1.03f else 1f
            scaleX = scale
            scaleY = scale
            shadowElevation = if (dragging) 20.dp.toPx() else 0f
            this.shape = shape
            clip = false
        }
        .then(
            if (!enabled) {
                Modifier
            } else {
                Modifier.pointerInput(index, count) {
                    detectDragGesturesAfterLongPress(
                        onDragStart = { state.start(index, ownHeightPx) },
                        onDrag = { change, amount ->
                            change.consume()
                            state.drag(amount.y)
                        },
                        onDragEnd = {
                            // 长按后一动没动：当作「长按菜单」，不要吞掉这个手势
                            if (!state.end(count)) onLongPressWithoutDrag?.invoke()
                        },
                        onDragCancel = { state.cancel() }
                    )
                }
            }
        )
}

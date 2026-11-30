package com.silviticas.dumplings.ui.nav.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.silviticas.dumplings.ui.style.DumplingsIcons
import com.silviticas.dumplings.ui.nav.BottomNavViewModel
import com.silviticas.dumplings.ui.redux.actions.NavigationAction
import com.silviticas.dumplings.ui.redux.selectState
import com.silviticas.dumplings.ui.redux.states.AccountDetailState
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.redux.states.HomeState
import com.silviticas.dumplings.ui.redux.states.InterconnectState
import com.silviticas.dumplings.ui.style.softShadow
import com.silviticas.dumplings.ui.redux.states.DumplingsState
import com.silviticas.dumplings.ui.redux.states.ScreenState
import com.silviticas.dumplings.ui.redux.states.SettingsState
import kotlinx.coroutines.launch
import org.reduxkotlin.compose.rememberDispatcher
import com.silviticas.dumplings.ui.style.Palette

/* 尺寸：整体比 2.5.0 大一档，和屏幕比例更协调 */
private val DockShape = RoundedCornerShape(50)
private val DockHeight = 70.dp
private val PlusSize = 64.dp
private val DockGap = 14.dp
private val IndicatorSize = 56.dp
private val DockIconSize = 24.dp

/**
 * 底部 Dock。
 *
 * - 三 Tab 与右侧加号**共用一块**玻璃底，只有一层背景，杜绝分段 alpha 叠出来的竖线
 * - 选中框用低阻尼 spring 滑到目标位（先冲过头再回正），不是线性平移
 * - 点任一 Tab 时 Dock 与右侧加号一起放大再回弹，两者是一个整体
 * - 宽度按屏宽三等分自适应，窄屏（360dp）也不会贴边溢出
 */
@Composable
fun DumplingsBottomBar(
    viewModel: BottomNavViewModel
) {
    val currentScreen: ScreenState by selectState<DumplingsState, ScreenState> { this.currentScreen }
    val dispatchAction = rememberDispatcher()

    var lastDockIndex by remember { mutableIntStateOf(0) }
    val selectedIndex = when (currentScreen) {
        // 互换之后：0 号位是「平台」（原互联的内容），1 号位是「全部」（原主页的内容）
        is InterconnectState -> 0
        is HomeState -> 1
        is SettingsState -> 2
        // 详情等二级页面沿用进入前的 Tab 高亮
        else -> lastDockIndex
    }
    LaunchedEffect(currentScreen) {
        if (currentScreen is HomeState ||
            currentScreen is InterconnectState ||
            currentScreen is SettingsState
        ) {
            lastDockIndex = selectedIndex
        }
    }

    // Dock 与加号的同步放大：点一下整体鼓起 4% 再弹回
    val scope = rememberCoroutineScope()
    val pulse = remember { Animatable(1f) }
    val breathe: () -> Unit = {
        scope.launch {
            pulse.animateTo(1.04f, tween(durationMillis = 110, easing = LinearOutSlowInEasing))
            pulse.animateTo(1f, spring(dampingRatio = 0.34f, stiffness = 380f))
        }
    }

    AnimatedVisibility(visible = currentScreen.showMainBottomAppBar) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 26.dp)
        ) {
            // 屏宽减去加号与间距后三等分，替代原来写死的 84dp
            val dockWidth = maxWidth - PlusSize - DockGap
            val itemWidth = dockWidth / 3

            val selectedOffset by animateDpAsState(
                targetValue = itemWidth * selectedIndex + (itemWidth - IndicatorSize) / 2,
                // 阻尼压到 0.42：位移会冲过头约 8% 再回正，读起来是"甩过去"而不是平移
                animationSpec = spring(
                    dampingRatio = 0.42f,
                    stiffness = 320f
                ),
                label = "dockSelectionOffset"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = pulse.value
                        scaleY = pulse.value
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(dockWidth)
                        .height(DockHeight)
                        .softShadow(
                            shape = DockShape,
                            blur = 16.dp,
                            spread = 0.dp,
                            offsetY = 4.dp,
                            color = Color(0x12101828)
                        )
                        .clip(DockShape)
                        // 一整块玻璃底：只有这一层背景，不再按 Tab 分段
                        .background(Color.White.copy(alpha = 0.66f))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x40FFFFFF),
                                    Color(0x0DFFFFFF)
                                )
                            )
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .offset(x = selectedOffset)
                            .align(Alignment.CenterStart)
                            .size(IndicatorSize)
                            .softShadow(
                                shape = CircleShape,
                                blur = 8.dp,
                                spread = 0.dp,
                                offsetY = 2.dp,
                                color = Color(0x12101828)
                            )
                            .background(Color.White, CircleShape)
                    )

                    Row(modifier = Modifier.fillMaxSize()) {
                        DockAction(
                            modifier = Modifier.width(itemWidth),
                            selected = selectedIndex == 0,
                            icon = painterResource(id = R.drawable.ic_tab_accounts),
                            label = "主页",
                            onClick = {
                                breathe()
                                dispatchAction(
                                    NavigationAction(InterconnectState(), clearBackStack = true)
                                )
                            }
                        )
                        DockAction(
                            modifier = Modifier.width(itemWidth),
                            selected = selectedIndex == 1,
                            icon = painterResource(id = R.drawable.ic_tab_home),
                            label = "账号",
                            onClick = {
                                breathe()
                                dispatchAction(
                                    NavigationAction(HomeState(), clearBackStack = true)
                                )
                            }
                        )
                        DockAction(
                            modifier = Modifier.width(itemWidth),
                            selected = selectedIndex == 2,
                            icon = painterResource(id = R.drawable.ic_tab_settings),
                            label = "设置",
                            onClick = {
                                breathe()
                                dispatchAction(
                                    NavigationAction(SettingsState, clearBackStack = true)
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.width(DockGap))

                Box(
                    modifier = Modifier
                        .size(PlusSize)
                        .softShadow(
                            shape = DockShape,
                            blur = 12.dp,
                            spread = 1.dp,
                            offsetY = 4.dp,
                            color = Color(0x26101828)
                        )
                        .clip(DockShape)
                        .background(Color.White.copy(alpha = 0.88f))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x3DFFFFFF),
                                    Color(0x0AFFFFFF)
                                )
                            )
                        )
                        .testTag("btnAdd")
                        .clickable { dispatchAction(NavigationAction(AccountDetailState())) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "添加",
                        modifier = Modifier.size(28.dp),
                        tint = Palette.FabIcon
                    )
                }
            }
        }
    }
}

@Composable
private fun DockAction(
    modifier: Modifier = Modifier,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.painter.Painter,
    label: String,
    onClick: () -> Unit
) {
    val tint = if (selected) Palette.TextPrimary else Palette.TextSecondary

    // 按下时缩到 0.92，松手弹回：手感上"按得动"，也顺带去掉水波纹
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.36f, stiffness = 800f),
        label = "dockItemScale"
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = icon,
            contentDescription = label,
            modifier = Modifier.size(DockIconSize),
            tint = tint
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = tint,
            maxLines = 1
        )
    }
}

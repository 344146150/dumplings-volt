package com.silviticas.dumplings.ui.home.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.home.SortingField
import com.silviticas.dumplings.ui.home.SortingOrder
import com.silviticas.dumplings.ui.style.DumplingsIcons
import com.silviticas.dumplings.ui.style.SimpleSearchField
import com.silviticas.dumplings.ui.style.Palette

/** 「更新」胶囊与搜索框之间的距离 */
private val CapsuleGap = 12.dp

@Composable
fun SearchBar(
    keyword: String?,
    updateKeyword: (keyword: String) -> Unit,
    updateSorting: (SortingField, SortingOrder) -> Unit,
    pendingUpdate: PendingUpdate? = null,
    onUpdateClick: () -> Unit = {},
    onPrivacyClick: () -> Unit = {}
) {
    var isMenuVisible by rememberSaveable { mutableStateOf(false) }

    // 胶囊宽度按文案量出来，不写死：中文「更新」两个字、英文 "Update" 六个字母，
    // 固定宽度总有一种语言会被压扁或留一大段空白。
    val label = stringResource(id = R.string.update_capsule_label)
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val labelWidth = with(density) {
        measurer.measure(
            text = label,
            style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        ).size.width.toDp()
    }
    val expandedWidth = labelWidth + 36.dp

    val visible = pendingUpdate != null
    val motion = tween<Dp>(durationMillis = 300, easing = FastOutSlowInEasing)
    // 同一条曲线同时驱动胶囊宽度与间距，搜索框靠 weight 在同一帧内让位，三者不会各走各的
    val capsuleWidth by animateDpAsState(
        targetValue = if (visible) expandedWidth else 0.dp,
        animationSpec = motion,
        label = "updateCapsuleWidth"
    )
    val gap by animateDpAsState(
        targetValue = if (visible) CapsuleGap else 0.dp,
        animationSpec = motion,
        label = "updateCapsuleGap"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SimpleSearchField(
            modifier = Modifier.weight(1f),
            value = keyword ?: "",
            onValueChange = { newValue ->
                updateKeyword(newValue)
            },
            placeholder = "输入关键词"
        ) {
            AnimatedVisibility(keyword.isNullOrBlank().not()) {
                IconButton(
                    modifier = Modifier.size(28.dp),
                    onClick = { updateKeyword("") }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "清空关键词",
                        modifier = Modifier.size(18.dp),
                        tint = Palette.TextSecondary
                    )
                }
            }

            Box {
                IconButton(
                    modifier = Modifier.size(28.dp),
                    onClick = { isMenuVisible = !isMenuVisible }
                ) {
                    Icon(
                        imageVector = DumplingsIcons.Sort,
                        contentDescription = "更多",
                        modifier = Modifier.size(18.dp),
                        tint = Palette.TextSecondary
                    )
                }
                // 排序已下线：列表顺序固定为站点首字母分组，这里只留「隐私」入口
                DropdownMenu(
                    expanded = isMenuVisible,
                    onDismissRequest = { isMenuVisible = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("隐私") },
                        onClick = {
                            isMenuVisible = false
                            onPrivacyClick()
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(gap))

        UpdateCapsule(
            width = capsuleWidth,
            alpha = if (visible) 1f else 0f,
            onClick = onUpdateClick
        )
    }
}

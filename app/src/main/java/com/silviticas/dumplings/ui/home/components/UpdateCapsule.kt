package com.silviticas.dumplings.ui.home.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.style.Palette

/** iOS 系统蓝（填充） */
private val UpdateBlue = Color(0xFF007AFF)

/** 描边比填充深一档，否则同色边框等于不存在，胶囊看起来是个纯色块而不是按钮 */
private val UpdateBlueStroke = Color(0xFF0062CC)

/** 胶囊高度：与搜索框一致 */
val UpdateCapsuleHeight: Dp = 44.dp

/**
 * 已检测到、尚未告知用户的新版本。
 *
 * 由 [com.silviticas.dumplings.ui.settings.applyUpdateCheckResult] 写进设置，
 * 首页在 PIN 通过后读取——不在这里发起任何网络请求。
 */
data class PendingUpdate(
    val versionCode: Int,
    val versionName: String,
    val downloadUrl: String?
)

/**
 * 搜索框右侧的「更新」胶囊。
 *
 * [width] 由外部动画驱动（0 → 实际宽度），所以这里不做任何自适应测量，
 * 收缩/展开的速度完全由调用方的 animateDpAsState 决定，搜索框靠 weight 在同一帧内跟着让位。
 */
@Composable
fun UpdateCapsule(
    width: Dp,
    alpha: Float,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .width(width)
            .height(UpdateCapsuleHeight)
            .graphicsLayer { this.alpha = alpha }
            .testTag("update_capsule")
            .then(
                // 宽度收成 0 时不要再吃点击事件，否则会挡住搜索框
                if (width > 1.dp) Modifier.clickable(onClick = onClick) else Modifier
            )
            .background(UpdateBlue, shape)
            .border(width = 1.4.dp, color = UpdateBlueStroke, shape = shape),
        contentAlignment = Alignment.Center
    ) {
        if (width > 1.dp) {
            Text(
                text = stringResource(id = R.string.update_capsule_label),
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

/**
 * 「更新」弹窗：只报版本号和下载入口，不假装能自动安装。
 */
@Composable
fun UpdateDialog(
    pending: PendingUpdate,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val hasUrl = !pending.downloadUrl.isNullOrBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(id = R.string.update_available_title)) },
        text = {
            Column {
                Text(
                    text = stringResource(id = R.string.app_name) + " " + pending.versionName,
                    fontSize = 15.sp
                )
                if (!hasUrl) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(id = R.string.update_no_url),
                        fontSize = 13.sp,
                        color = Palette.TextSecondary
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = hasUrl,
                onClick = {
                    pending.downloadUrl?.let { url ->
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                    }
                    onDismiss()
                }
            ) {
                Text(text = stringResource(id = R.string.update_download))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(id = R.string.update_later))
            }
        }
    )
}

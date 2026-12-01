package com.silviticas.dumplings.ui.commonComponents

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import com.silviticas.dumplings.R

/**
 * Toast 与剪贴板的普通函数（替代原 redux 的 UtilityMiddleware）。
 *
 * 调用方直接拿 LocalContext 使用；复制成功后的提示由调用方自己补一条 showToast，
 * 与原中间件「CopyToClipboard 成功后派发 ToastAction(successMessage)」的行为一致。
 */
fun Context.showToast(@StringRes textRes: Int) {
    Toast.makeText(this, textRes, Toast.LENGTH_SHORT).show()
}

fun Context.showToast(text: String) {
    Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
}

fun Context.copyToClipboard(text: String) {
    val clipboard = ContextCompat.getSystemService(this, ClipboardManager::class.java)
    val clip = ClipData.newPlainText("Dumplings", text)
    clipboard?.setPrimaryClip(clip)
}

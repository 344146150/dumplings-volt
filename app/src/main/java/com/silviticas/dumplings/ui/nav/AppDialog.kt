package com.silviticas.dumplings.ui.nav

import android.net.Uri

/**
 * 全局弹窗状态（替代原 redux 的 DialogState 槽位）。
 *
 * 由 Dashboard 根组合持有，RestoreImporter 通过回调设置；
 * 密钥短语校验 / 忘记密钥短语两个弹窗目前没有外部入口，
 * 保留类型与接线（原 UpdateDialogAction(ValidateKeyPhrase) 分支按 PRD 保留）。
 */
sealed interface AppDialog {
    data object ValidateKeyPhrase : AppDialog
    data object ForgotKeyPhrase : AppDialog
    data class RestoreKeyPass(val fileUri: Uri) : AppDialog
    data class RestoreChrome(val fileUri: Uri) : AppDialog
}

package com.silviticas.common.data

import androidx.annotation.Keep
import kotlinx.serialization.Serializable

const val DEFAULT_PASSWORD_LENGTH = 10f

@Keep
@Serializable
data class UserSettings(
    val keyPassPassword: String? = null,
    val dbPassword: String? = null,
    @Deprecated("Use passwordConfig instead")
    val defaultPasswordLength: Float = DEFAULT_PASSWORD_LENGTH,
    val backupKey: String? = null,
    val isBiometricEnable: Boolean = false,
    val backupDirectory: String? = null,
    val backupTime: Long? = null,
    val autoBackupEnable: Boolean = false,
    val overrideAutoBackup: Boolean = false,
    val lastAppVersion: Int? = null,
    val currentAppVersion: Int? = null,
    val passwordConfig: PasswordConfig = PasswordConfig.Initial,
    val passwordHint: String? = null,
    val biometricLoginTimeoutEnable: Boolean? = null,
    val lastPasswordLoginTime: Long? = null,
    val lastKeyPhraseEnterTime: Long? = null,
    val autoLockEnabled: Boolean? = true,
    /** 自动检查新版本（含 24 小时周期的后台检查）。默认关闭：这是唯一会主动出网的行为，交给用户自己开 */
    val autoUpdateEnabled: Boolean = false,
    /** 上次成功检查更新的时间戳，null 表示从未检查 */
    val lastUpdateCheckTime: Long? = null,
    /** 已查到但还没告知用户的新版本号（versionCode），null 表示没有待提示的更新 */
    val pendingUpdateCode: Int? = null,
    val pendingUpdateVersion: String? = null,
    val pendingUpdateUrl: String? = null,
    /** 上次弹出更新提示的时间；忽略后 24 小时内不再打扰 */
    val lastUpdatePromptTime: Long? = null,
    /**
     * 主页左侧栏的图标顺序（内置平台 key 与自建站点 key 混排）。
     *
     * 空列表表示"没拖过"，按内置顺序 + 站点创建时间排；
     * 拖过一次就把整列 key 存进来，此后以它为准，新出现的 key 追加到末尾。
     */
    val providerOrder: List<String> = emptyList(),
    /*
     * 以下四个字段属于已下线的"自定义壁纸"功能。
     * 不能直接删除：UserSettings 以 kotlinx.serialization 存成 user-settings.json，
     * 解码用的是默认 Json（未开 ignoreUnknownKeys），老用户文件里带着这四个键，
     * 删掉字段会直接抛 SerializationException，连带 dbPassword 一起读不出来，
     * 表现为"打开就要求重新设密码"。等哪天给序列化加上 ignoreUnknownKeys 再一起移除。
     */
    /** 已下线：锁屏自定义背景 */
    val lockBackgroundUri: String? = null,
    /** 已下线：锁屏背景模糊开关 */
    val lockBackgroundBlur: Boolean = true,
    /** 已下线：应用内自定义背景 */
    val appBackgroundUri: String? = null,
    /** 已下线：应用内背景模糊开关 */
    val appBackgroundBlur: Boolean = true,
    /** 用户自建的站点；账号用 provider 字段存 site.key，一个站点可挂多个账号 */
    val customSites: List<CustomSite> = emptyList()
) {
  fun isKeyPresent() = backupKey != null
}

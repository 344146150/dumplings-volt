object Deps {

    object Compose {
        val ui by lazy { "androidx.compose.ui:ui:${Versions.compose}" }
        val uiTooling by lazy { "androidx.compose.ui:ui-tooling:${Versions.compose}" }
        val uiToolingPreview by lazy { "androidx.compose.ui:ui-tooling-preview:${Versions.compose}" }
        val uiViewBinding by lazy { "androidx.compose.ui:ui-viewbinding:${Versions.compose}" }
        val activity by lazy { "androidx.activity:activity-compose:${Versions.activity}" }
        val runtimeLiveData by lazy { "androidx.compose.runtime:runtime-livedata:${Versions.compose}" }
    }

    object Lifecycle {
        val viewModelCompose by lazy { "androidx.lifecycle:lifecycle-viewmodel-compose:${Versions.lifecycle}" }
        val viewModelKtx by lazy { "androidx.lifecycle:lifecycle-viewmodel-ktx:${Versions.lifecycle}" }
        val runtimeCompose by lazy { "androidx.lifecycle:lifecycle-runtime-compose:${Versions.lifecycle}" }
    }

    /** 拼音：账户列表按名称首字母分组时，中文要按拼音字母归位 */
    object Pinyin {
        val pinyin4j by lazy { "com.belerweb:pinyin4j:${Versions.pinyin}" }
    }

}

pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
    }

    // ruler 官方只发实现模块（ruler-gradle-plugin），没发布 plugin marker，
    // plugins {} DSL 无法按 id 解析，这里显式把 id 映射到模块坐标。
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id == "com.spotify.ruler") {
                useModule("com.spotify.ruler:ruler-gradle-plugin:2.0.0-beta-3")
            }
        }
    }

}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_PROJECT)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "dumplings-volt"
include(":app")
include(":common")
include(":baselineprofile")

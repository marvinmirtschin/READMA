// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    id("com.android.application") version "8.2.0" apply false
    id("com.android.library") version "8.2.0" apply false
    id("org.jetbrains.kotlin.android") version "1.9.10" apply false
    id("com.google.dagger.hilt.android") version "2.48" apply false
    id("kotlin-kapt") version "1.9.10" apply false
}

ext {
    set("compose_bom_version", "2023.10.01")
    set("hilt_version", "2.48")
    set("room_version", "2.6.0")
    set("work_version", "2.8.1")
    set("coil_version", "2.5.0")
    set("navigation_version", "2.7.5")
    set("datastore_version", "1.0.0")
    set("okhttp_version", "4.12.0")
    set("jsoup_version", "1.16.2")
    set("junit_version", "5.10.0")
    set("mockk_version", "1.13.8")
}

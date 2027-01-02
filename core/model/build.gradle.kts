plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.kotlin.plugin.serialization")
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
    // @Immutable tren model UI (HomeUi/EnergyUi/SecurityUi/HomeEntity):
    // bao Compose compiler cac data class nay stable du chua List/Map,
    // de the con skip recompose khi gia tri bang nhau (equals) thay vi
    // recompose moi tick entity. Chi can annotation luc bien dich —
    // module compose nao dung model cung da co runtime qua ui.
    compileOnly(platform("androidx.compose:compose-bom:2026.12.00"))
    compileOnly("androidx.compose.runtime:runtime")
}

plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation(project(":card-annotation"))
    implementation(libs.symbol.processing.api)
    implementation(libs.kotlinpoet)
    implementation(libs.kotlinpoet.ksp)
}

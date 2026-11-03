plugins {
    id("matrix.java.library")
    alias(libs.plugins.ksp)
}

dependencies {
    implementation(libs.dagger)
    ksp(libs.dagger.compiler)
}

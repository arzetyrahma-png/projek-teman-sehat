// Berkas build tingkat atas. Pengaturan di sini berlaku untuk semua modul.
buildscript {
  dependencies {
    // AGP 9.0 membatasi versi KSP. Versi KSP ditetapkan di classpath supaya yang dipakai 2.3.14.
    classpath(libs.ksp.gradle.plugin)
  }
}

plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.compose.compiler) apply false
  alias(libs.plugins.kotlin.serialization) apply false
  alias(libs.plugins.room) apply false
}

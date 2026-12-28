import com.ncorti.ktfmt.gradle.TrailingCommaManagementStrategy

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.detekt)
  alias(libs.plugins.ktfmt)
}

android {
  buildFeatures { compose = true }

  compileSdk { version = release(37) { minorApiLevel = 2 } }

  defaultConfig {
    applicationId = "com.takt"
    minSdk = 28
    targetSdk = 37
    versionCode = 1
    versionName = "1.0"
  }

  lint {
    checkAllWarnings = true
    checkTestSources = true
    disable += "MissingApplicationIcon"
    printTextReport = true
  }

  namespace = "com.takt"
}

dependencies {
  constraints { implementation(libs.androidx.lifecycle.runtime) }

  detektPlugins(libs.compose.rules)
  detektPlugins(libs.detekt.ktlint)
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.foundation.layout)
  implementation(libs.androidx.pdf.compose)
  implementation(libs.androidx.pdf.document.service)
  lintChecks(libs.security.lints)
  lintChecks(libs.slack.lints)
}

detekt {
  allRules = true
  buildUponDefaultConfig = true
  config.setFrom("detekt.yml")
}

kotlin {
  compilerOptions {
    extraWarnings = true
    freeCompilerArgs.addAll(
      "-Xjsr305=strict", "-Xreturn-value-checker=full", "-Xstrict-equality-for-structural-classes")
    progressiveMode = true
  }
}

ktfmt {
  googleStyle()
  preserveLambdaBreaks = false
  trailingCommaManagementStrategy = TrailingCommaManagementStrategy.NONE
}

tasks.check { dependsOn("detektMain", "detektTest") }

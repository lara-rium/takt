import com.ncorti.ktfmt.gradle.TrailingCommaManagementStrategy

plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.compose.compiler) apply false
  alias(libs.plugins.detekt) apply false
  alias(libs.plugins.ktfmt)
}

ktfmt {
  googleStyle()
  preserveLambdaBreaks = false
  trailingCommaManagementStrategy = TrailingCommaManagementStrategy.NONE
}

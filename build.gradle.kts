// Top-level build file where you can add configuration options common to all sub-projects/modules.
System.setProperty("java.awt.headless", "true")
val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
  val msg = throwable.message.orEmpty()
  if (thread.name.startsWith("AWT-EventQueue") &&
      throwable is NullPointerException &&
      msg.contains("ApplicationManager.getApplication()")
  ) {
    // Suppress benign post-disposal KSP IntelliJ ApplicationManager AWT callback race
    return@setDefaultUncaughtExceptionHandler
  }
  previousHandler?.uncaughtException(thread, throwable)
}

plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
  alias(libs.plugins.secrets) apply false
  alias(libs.plugins.google.services) apply false
}

pluginManagement {
  repositories {
    gradlePluginPortal()
    mavenCentral()
    // Плагин соглашений standards.kotlin публикуется только в GitHub Packages стандарта: без gpr.user/gpr.key не скачать.
    maven {
      url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/engineering-standards")
      credentials {
        username = providers.gradleProperty(/* propertyName = */ "gpr.user")
          .orNull
        password = providers.gradleProperty(/* propertyName = */ "gpr.key")
          .orNull
      }
    }
  }
}

plugins {
  id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    mavenCentral()
  }
}

rootProject.name = "kotestkit"
include("serialization")

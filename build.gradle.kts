import kotlin.text.set

// =============================
// build.gradle.kts (raiz) – IntelliJ Platform Gradle Plugin 2.x
// =============================
plugins {
    id("org.jetbrains.kotlin.jvm") version "2.1.0"
    id("org.jetbrains.intellij.platform") version "2.7.2"
}

group = "com.gemper"
version = "0.1.0"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        // IntelliJ Community 2025.1
        create("IC", "2025.1")

        // Usa o plugin Kotlin que já vem na IDE (traz org.jetbrains.kotlin.psi.*)
        bundledPlugin("org.jetbrains.kotlin")

        // Framework de testes da plataforma (opcional)
        testFramework(org.jetbrains.intellij.platform.gradle.TestFrameworkType.Platform)
    }
}

intellijPlatform {
    pluginConfiguration {
        ideaVersion {
            sinceBuild = "251" // 2025.1
        }
        changeNotes = """
            Initial version
        """.trimIndent()
    }
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
    }
}
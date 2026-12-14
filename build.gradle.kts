plugins {
    kotlin("jvm") version "2.4.20"
    application
    jacoco
}

group = "com.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

// ===== JavaFX: версия и платформенный classifier =====
// Классификатор нужен, потому что артефакты org.openjfx содержат
// нативные библиотеки, разные для win/mac/linux.
val javafxVersion = "21.0.6"
val javafxClassifier: String = run {
    val os = System.getProperty("os.name").lowercase()
    val arch = System.getProperty("os.arch").lowercase()
    val isArm = arch.contains("aarch64") || arch.contains("arm64")
    when {
        os.contains("win") -> "win"
        os.contains("mac") -> if (isArm) "mac-aarch64" else "mac"
        else -> if (isArm) "linux-aarch64" else "linux"
    }
}

dependencies {
    // JSON-сериализация — та же библиотека, что в lab1
    implementation("org.json:json:20240303")

    // JavaFX (программная разметка, без FXML)
    implementation("org.openjfx:javafx-base:$javafxVersion:$javafxClassifier")
    implementation("org.openjfx:javafx-graphics:$javafxVersion:$javafxClassifier")
    implementation("org.openjfx:javafx-controls:$javafxVersion:$javafxClassifier")

    // ===== Тестирование (л.р.4) =====
    testImplementation(kotlin("test"))                                // ассерты в стиле Kotlin
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")      // JUnit 5 + @ParameterizedTest
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")     // Gradle 9 не подставляет сам
    testImplementation("org.openjdk.jol:jol-core:0.17")               // точный размер объектов (память)
}

kotlin {
    jvmToolchain(21)
}

application {
    // Главный класс консольной демонстрации (файл MainDemo.kt, top-level main)
    mainClass.set("com.example.lab3_kitpo.MainDemoKt")

    // Чтобы кириллица в консольном выводе не превращалась в кракозябры
    applicationDefaultJvmArgs = listOf("-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8")
}

tasks.test {
    useJUnitPlatform {
        excludeTags("perf")            // обычный прогон быстрый и без таймингов
    }
    finalizedBy(tasks.jacocoTestReport)
    testLogging {
        events("passed", "failed", "skipped")
        showStandardStreams = true     // println из тестов попадает в лог прогона
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
}

// Тяжёлые тесты производительности и памяти: gradlew.bat perfTest
tasks.register<Test>("perfTest") {
    group = "verification"
    description = "Тестирование производительности и профилирование памяти метода сортировки"
    testClassesDirs = sourceSets["test"].output.classesDirs
    classpath = sourceSets["test"].runtimeClasspath
    useJUnitPlatform { includeTags("perf") }
    shouldRunAfter(tasks.test)
    testLogging {
        events("passed", "failed")
        showStandardStreams = true
    }
}

// Отдельный таск для запуска GUI из консоли: gradlew.bat runGui
tasks.register<JavaExec>("runGui") {
    group = "application"
    description = "Запуск GUI-приложения (JavaFX)"
    mainClass.set("com.example.lab3_kitpo.gui.GuiAppKt")
    classpath = sourceSets["main"].runtimeClasspath
}
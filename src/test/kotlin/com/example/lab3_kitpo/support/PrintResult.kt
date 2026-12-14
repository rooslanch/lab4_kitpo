package com.example.lab3_kitpo.support

import org.junit.jupiter.api.extension.ExtensionContext
import org.junit.jupiter.api.extension.TestWatcher
import java.util.Optional

/**
 * Печатает результат каждого теста в консоль: PASS / FAIL / ABORT / SKIP + имя теста.
 *
 * Требование л.р.4: «фиксировать нормальное и ошибочное выполнение каждого теста».
 * Подключается к классу тестов аннотацией @ExtendWith(PrintResult::class).
 * Вывод попадает в лог прогона (showStandardStreams = true) и в отчёт Gradle.
 */
class PrintResult : TestWatcher {

    private fun name(context: ExtensionContext): String = context.displayName

    override fun testSuccessful(context: ExtensionContext) {
        println("PASS  ${name(context)}")
    }

    override fun testFailed(context: ExtensionContext, cause: Throwable?) {
        println("FAIL  ${name(context)} — ${cause?.message}")
    }

    override fun testAborted(context: ExtensionContext, cause: Throwable?) {
        println("ABORT ${name(context)} — ${cause?.message}")
    }

    override fun testDisabled(context: ExtensionContext, reason: Optional<String>) {
        println("SKIP  ${name(context)} — ${reason.orElse("без причины")}")
    }
}

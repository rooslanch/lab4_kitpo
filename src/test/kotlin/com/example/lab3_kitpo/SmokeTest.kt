package com.example.lab3_kitpo

import com.example.lab3_kitpo.support.IntValue
import com.example.lab3_kitpo.support.PrintResult
import com.example.lab3_kitpo.support.assertSorted
import com.example.lab3_kitpo.support.ints
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Дымовой тест: проверяет, что собранная инфраструктура работает
 * (тестовый ТД, построение списка, компаратор, assertSorted, PrintResult).
 */
@ExtendWith(PrintResult::class)
@DisplayName("Батч 1. Smoke: инфраструктура тестов")
class SmokeTest {

    @Test
    @DisplayName("сортировка трех элементов по возрастанию")
    fun sortThree() {
        val list = ints(3, 1, 2)
        list.sort(IntValue.COMPARATOR)
        assertSorted(listOf(1, 2, 3), list)
    }

    @Test
    @DisplayName("пустой список не меняется")
    fun sortEmpty() {
        val list = ints()
        list.sort(IntValue.COMPARATOR)
        assertSorted(emptyList<Int>(), list)
    }
}

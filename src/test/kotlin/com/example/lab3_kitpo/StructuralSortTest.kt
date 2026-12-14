package com.example.lab3_kitpo

import com.example.lab3_kitpo.list.SinglyLinkedList
import com.example.lab3_kitpo.support.IntValue
import com.example.lab3_kitpo.support.PrintResult
import com.example.lab3_kitpo.support.assertSameContent
import com.example.lab3_kitpo.support.assertSorted
import com.example.lab3_kitpo.support.ints
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Батч 2. Структурное тестирование метода сортировки.
 *
 * Цель (по заданию): покрытие операторов, условий и путей в методах
 * SinglyLinkedList.sort / mergeSort / middle / merge.
 *
 * Карта покрытия:
 *  - sort:      head?.next == null  -> пусто / один / два и более
 *  - mergeSort: node?.next == null  -> рекурсивное дно (1 элемент)
 *  - middle:    fast != null && fast.next != null -> три комбинации (n=2, n=3, n>=4)
 *  - merge:     append: last == null (первое добавление / последующие)
 *               while: left != null && right != null (оба непусты / левый кончился / правый кончился)
 *               compare <= 0 (true / false)
 *               rest = left ?: right (левая ветвь / правая ветвь)
 *  - sort:      while (last?.next != null) -> цикл выполняется и завершается
 */
@ExtendWith(PrintResult::class)
@Tag("structural")
@DisplayName("Батч 2. Структурное тестирование: операторы, условия, пути")
class StructuralSortTest {

    // ==================== sort: head?.next == null ====================

    @Test
    @DisplayName("пустой список: head == null")
    fun emptyList() {
        val list = ints()
        list.sort(IntValue.COMPARATOR)
        assertSorted(emptyList<Int>(), list)
    }

    @Test
    @DisplayName("один элемент: head.next == null")
    fun singleElement() {
        val list = ints(7)
        list.sort(IntValue.COMPARATOR)
        assertSorted(listOf(7), list)
    }

    @Test
    @DisplayName("два элемента по возрастанию")
    fun twoAscending() {
        val list = ints(1, 2)
        list.sort(IntValue.COMPARATOR)
        assertSorted(listOf(1, 2), list)
    }

    @Test
    @DisplayName("два элемента по убыванию (одна перестановка)")
    fun twoDescending() {
        val list = ints(2, 1)
        list.sort(IntValue.COMPARATOR)
        assertSorted(listOf(1, 2), list)
    }

    @Test
    @DisplayName("два равных элемента")
    fun twoEqual() {
        val list = ints(5, 5)
        list.sort(IntValue.COMPARATOR)
        assertSorted(listOf(5, 5), list)
    }

    // ==================== middle: fast != null && fast.next != null ====================

    @Test
    @DisplayName("три элемента: цикл middle выполняется один раз")
    fun threeElements() {
        val list = ints(3, 1, 2)
        list.sort(IntValue.COMPARATOR)
        assertSorted(listOf(1, 2, 3), list)
    }

    @Test
    @DisplayName("четыре элемента: ровное деление пополам")
    fun fourElements() {
        val list = ints(4, 3, 2, 1)
        list.sort(IntValue.COMPARATOR)
        assertSorted(listOf(1, 2, 3, 4), list)
    }

    @Test
    @DisplayName("пять элементов: нечетная длина")
    fun fiveElements() {
        val list = ints(5, 1, 4, 2, 3)
        list.sort(IntValue.COMPARATOR)
        assertSorted(listOf(1, 2, 3, 4, 5), list)
    }

    @Test
    @DisplayName("шесть элементов")
    fun sixElements() {
        val list = ints(6, 5, 4, 3, 2, 1)
        list.sort(IntValue.COMPARATOR)
        assertSorted(listOf(1, 2, 3, 4, 5, 6), list)
    }

    @Test
    @DisplayName("семь элементов (2^3 - 1)")
    fun sevenElements() {
        val list = ints(7, 6, 5, 4, 3, 2, 1)
        list.sort(IntValue.COMPARATOR)
        assertSorted(listOf(1, 2, 3, 4, 5, 6, 7), list)
    }

    @Test
    @DisplayName("восемь элементов (2^3)")
    fun eightElements() {
        val list = ints(8, 7, 6, 5, 4, 3, 2, 1)
        list.sort(IntValue.COMPARATOR)
        assertSorted(listOf(1, 2, 3, 4, 5, 6, 7, 8), list)
    }

    // ==================== merge: compare <= 0 ====================

    @Test
    @DisplayName("уже отсортирован: все сравнения дают true")
    fun alreadySorted() {
        val list = ints(1, 2, 3, 4, 5, 6, 7, 8, 9, 10)
        list.sort(IntValue.COMPARATOR)
        assertSorted((1..10).toList(), list)
    }

    @Test
    @DisplayName("обратный порядок: все сравнения дают false")
    fun reverseSorted() {
        val list = ints(10, 9, 8, 7, 6, 5, 4, 3, 2, 1)
        list.sort(IntValue.COMPARATOR)
        assertSorted((1..10).toList(), list)
    }

    // ==================== merge: какой подсписок кончается первым ====================

    @Test
    @DisplayName("левый подсписок кончается первым: rest = правая половина")
    fun leftExhaustedFirst() {
        val list = ints(1, 2, 3, 10, 20, 30)
        list.sort(IntValue.COMPARATOR)
        assertSorted(listOf(1, 2, 3, 10, 20, 30), list)
    }

    @Test
    @DisplayName("правый подсписок кончается первым: rest = левая половина")
    fun rightExhaustedFirst() {
        val list = ints(10, 20, 30, 1, 2, 3)
        list.sort(IntValue.COMPARATOR)
        assertSorted(listOf(1, 2, 3, 10, 20, 30), list)
    }

    @Test
    @DisplayName("сложный неупорядоченный набор (смешанные пути слияния)")
    fun mixedPaths() {
        val values = intArrayOf(15, 3, 9, 1, 12, 7, 20, 2, 18, 5, 11, 4, 8, 19, 6, 14, 10, 17, 13, 16)
        val list = ints(*values)
        list.sort(IntValue.COMPARATOR)
        assertSorted(values.sorted().toList(), list)
    }

    @Test
    @DisplayName("повторяющиеся значения: сравнение <= дает true")
    fun duplicates() {
        val list = ints(2, 1, 2, 1, 2, 1)
        list.sort(IntValue.COMPARATOR)
        assertSorted(listOf(1, 1, 1, 2, 2, 2), list)
    }

    // ==================== sort: размер, повторный вызов, работоспособность ====================

    @Test
    @DisplayName("сортировка не изменяет состав и размер")
    fun sizeAndContentPreserved() {
        val values = intArrayOf(9, 4, 7, 1, 8, 2, 6, 3, 5)
        val list = ints(*values)
        val sizeBefore = list.size
        list.sort(IntValue.COMPARATOR)
        kotlin.test.assertEquals(sizeBefore, list.size, "Размер списка изменился")
        assertSameContent(values.toList(), list)
    }

    @Test
    @DisplayName("повторная сортировка: путь обновления tail в sort")
    fun sortTwice() {
        val list = ints(7, 2, 9, 1, 5)
        list.sort(IntValue.COMPARATOR)
        list.sort(IntValue.COMPARATOR)
        assertSorted(listOf(1, 2, 5, 7, 9), list)
        kotlin.test.assertEquals(5, list.size)
    }

    @Test
    @DisplayName("после сортировки список остается рабочим (addToEnd идет в конец)")
    fun listUsableAfterSort() {
        val list: SinglyLinkedList<IntValue> = ints(4, 1, 3)
        list.sort(IntValue.COMPARATOR)
        list.addToEnd(IntValue(99))
        assertSorted(listOf(1, 3, 4, 99), list)
    }
}

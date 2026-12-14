package com.example.lab3_kitpo.support

import com.example.lab3_kitpo.types.Comparator

/**
 * Обёртка над компаратором со счётчиком вызовов compare.
 *
 * Программный счётчик трудоёмкости: у сортировки слиянием число сравнений
 * оценивается как n*log2(n) (для n элементов). Не зависит от «грязного»
 * времени работы, поэтому удобен для проверки сложности в тестах.
 */
class CountingComparator<T>(private val delegate: Comparator<T>) : Comparator<T> {

    var calls: Long = 0
        private set

    override fun compare(a: T, b: T): Int {
        calls++
        return delegate.compare(a, b)
    }

    fun reset() {
        calls = 0
    }
}

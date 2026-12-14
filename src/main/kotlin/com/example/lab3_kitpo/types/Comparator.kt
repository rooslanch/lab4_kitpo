package com.example.lab3_kitpo.types

/**
 * Компаратор — SAM-интерфейс (порт `interface Comparator` из lab1).
 *
 * Отличие от lab1: интерфейс обобщён по типу элемента, поэтому
 * реализации не кастуют `Object` вручную. Благодаря `fun interface`
 * компаратор можно задавать лямбдой: `Comparator { a, b -> ... }`.
 */
fun interface Comparator<T> {
    fun compare(a: T, b: T): Int
}

package com.example.lab3_kitpo.types

import java.io.InputStreamReader

/**
 * Прототип хранимого типа данных (Layer 1).
 *
 * Отличие от lab1 (`interface UserType`, работавший с `Object`):
 * интерфейс обобщён по типу `T`, поэтому `create()` / `copy()` / `parseValue()`
 * возвращают конкретный тип без кастов на стороне вызывающего кода.
 *
 * `clone()` из lab1 переименован в [copy]: в Kotlin `clone()` наследуется
 * из `Any` как `protected`, и объявление публичного `clone()` создаёт конфликт.
 */
interface UserType<T : Any> {

    /** Имя типа — ключ в фабрике и в сериализации. */
    fun typeName(): String

    /** Создаёт новый пустой экземпляр. */
    fun create(): T

    /** Создаёт копию текущего экземпляра. */
    fun copy(): T

    /**
     * Читает одно значение из потока (посимвольно до '\n').
     * Посимвольное чтение — чтобы не «съесть» данные следующих строк
     * при повторных вызовах на одном потоке.
     */
    fun readValue(input: InputStreamReader): T

    /** Парсит строковое представление значения. */
    fun parseValue(ss: String): T

    /** Возвращает компаратор для этого типа. */
    fun getTypeComparator(): Comparator<T>
}

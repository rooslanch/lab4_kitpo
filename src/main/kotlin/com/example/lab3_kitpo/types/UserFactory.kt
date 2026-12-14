package com.example.lab3_kitpo.types

import com.example.lab3_kitpo.types.impl.IntegerBitSet
import com.example.lab3_kitpo.types.impl.StringType

/**
 * Фабрика хранимых типов данных (Layer 1).
 *
 * Хранит зарегистрированные прототипы [UserType] по имени типа.
 * Для добавления нового ТД достаточно создать класс, реализующий [UserType],
 * и добавить его экземпляр через [register] — никакие другие изменения не нужны.
 *
 * Отличие от lab1: `object` вместо класса со статическим поведением,
 * и `UserType<*>` (star-projection) вместо сырого типа.
 */
object UserFactory {

    private val prototypes = LinkedHashMap<String, UserType<*>>()

    init {
        register(IntegerBitSet())
        register(StringType())
    }

    /** Регистрирует прототип нового хранимого типа. */
    fun register(type: UserType<*>) {
        prototypes[type.typeName()] = type
    }

    /** Возвращает список имён зарегистрированных типов (для выпадающего списка в GUI). */
    fun getTypeNameList(): List<String> = prototypes.keys.toList()

    /** Возвращает прототип-строитель по имени типа (null — если тип не зарегистрирован). */
    fun getBuilderByName(name: String): UserType<*>? = prototypes[name]
}

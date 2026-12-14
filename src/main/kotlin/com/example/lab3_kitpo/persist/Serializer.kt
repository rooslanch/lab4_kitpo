package com.example.lab3_kitpo.persist

import com.example.lab3_kitpo.list.SinglyLinkedList
import com.example.lab3_kitpo.types.UserType
import java.nio.file.Path

/**
 * Абстракция сериализатора структуры данных.
 *
 * Позволяет подменять формат хранения (текст, JSON и т.д.)
 * без изменений в GUI и демонстрационном main.
 *
 * Отличие от lab1: фабрика типов больше не передаётся параметром —
 * используется синглтон [com.example.lab3_kitpo.types.UserFactory].
 *
 * @param T тип элементов списка
 */
interface Serializer<T : Any> {

    /** Сохраняет список в файл; [typePrototype] нужен для записи имени типа. */
    fun save(typePrototype: UserType<*>, list: SinglyLinkedList<T>, path: Path)

    /** Читает только имя типа из файла, не загружая данные (null — если не определено). */
    fun peekTypeName(path: Path): String?

    /** Загружает список из файла; прототип берётся из фабрики по имени типа. */
    fun load(path: Path): SinglyLinkedList<T>
}

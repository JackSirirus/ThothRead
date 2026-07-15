package io.legado.app.data.repository

import io.legado.app.data.entities.BookSource
import io.legado.app.data.entities.BookSourcePart
import kotlinx.coroutines.flow.Flow

interface BookSourceRepository {

    fun flowAll(): Flow<List<BookSourcePart>>

    fun flowEnabled(): Flow<List<BookSourcePart>>

    fun flowExplore(): Flow<List<BookSourcePart>>

    fun flowSearch(searchKey: String): Flow<List<BookSourcePart>>

    fun flowGroupSearch(searchKey: String): Flow<List<BookSourcePart>>

    fun search(searchKey: String): List<BookSource>

    fun getBookSource(key: String): BookSource?

    fun getBookSourcePart(key: String): BookSourcePart?

    fun getBookSourceAddBook(baseUrl: String): BookSource?

    fun has(key: String): Boolean

    fun all(): List<BookSource>

    fun allEnabled(): List<BookSource>

    fun allGroups(): List<String>

    fun flowGroups(): Flow<List<String>>

    fun allEnabledGroups(): List<String>

    fun flowEnabledGroups(): Flow<List<String>>

    fun insert(vararg bookSource: BookSource)

    fun update(vararg bookSource: BookSource)

    fun delete(vararg bookSource: BookSource)

    fun delete(key: String)

    fun enable(bookSourceUrl: String, enable: Boolean)

    fun enableExplore(bookSourceUrl: String, enable: Boolean)

    fun upOrder(bookSources: List<BookSourcePart>)

    fun upGroup(bookSources: List<BookSourcePart>)

    fun allCount(): Int

    fun getByGroup(group: String): List<BookSource>

    fun getEnabledByGroup(group: String): List<BookSource>

    val minOrder: Int

    val maxOrder: Int

    val noGroup: List<BookSource>

    val allDisabled: List<BookSource>

    val allLogin: List<BookSource>

    val allNoGroup: List<BookSource>

    val allEnabledExplore: List<BookSource>

    val allDisabledExplore: List<BookSource>

    fun groupSearch(searchKey: String): List<BookSource>

    fun enable(enable: Boolean, bookSources: List<BookSourcePart>)

    fun enableExplore(enable: Boolean, bookSources: List<BookSourcePart>)
}

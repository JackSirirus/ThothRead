package io.legado.app.data.repository.impl

import io.legado.app.data.dao.BookSourceDao
import io.legado.app.data.entities.BookSource
import io.legado.app.data.entities.BookSourcePart
import io.legado.app.data.repository.BookSourceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookSourceRepositoryImpl @Inject constructor(
    private val bookSourceDao: BookSourceDao
) : BookSourceRepository {

    override fun flowAll(): Flow<List<BookSourcePart>> = bookSourceDao.flowAll()

    override fun flowEnabled(): Flow<List<BookSourcePart>> = bookSourceDao.flowEnabled()

    override fun flowExplore(): Flow<List<BookSourcePart>> = bookSourceDao.flowExplore()

    override fun flowSearch(searchKey: String): Flow<List<BookSourcePart>> =
        bookSourceDao.flowSearch(searchKey)

    override fun flowGroupSearch(searchKey: String): Flow<List<BookSourcePart>> =
        bookSourceDao.flowGroupSearch(searchKey)

    override fun search(searchKey: String): List<BookSource> = bookSourceDao.search(searchKey)

    override fun getBookSource(key: String): BookSource? = bookSourceDao.getBookSource(key)

    override fun getBookSourcePart(key: String): BookSourcePart? = bookSourceDao.getBookSourcePart(key)

    override fun getBookSourceAddBook(baseUrl: String): BookSource? =
        bookSourceDao.getBookSourceAddBook(baseUrl)

    override fun has(key: String): Boolean = bookSourceDao.has(key)

    override fun all(): List<BookSource> = bookSourceDao.all

    override fun allEnabled(): List<BookSource> = bookSourceDao.allEnabled

    override fun allGroups(): List<String> = bookSourceDao.allGroups()

    override fun flowGroups(): Flow<List<String>> = bookSourceDao.flowGroups()

    override fun allEnabledGroups(): List<String> = bookSourceDao.allEnabledGroups()

    override fun flowEnabledGroups(): Flow<List<String>> = bookSourceDao.flowEnabledGroups()

    override fun insert(vararg bookSource: BookSource) = bookSourceDao.insert(*bookSource)

    override fun update(vararg bookSource: BookSource) = bookSourceDao.update(*bookSource)

    override fun delete(vararg bookSource: BookSource) = bookSourceDao.delete(*bookSource)

    override fun delete(key: String) = bookSourceDao.delete(key)

    override fun enable(bookSourceUrl: String, enable: Boolean) =
        bookSourceDao.enable(bookSourceUrl, enable)

    override fun enableExplore(bookSourceUrl: String, enable: Boolean) =
        bookSourceDao.enableExplore(bookSourceUrl, enable)

    override fun upOrder(bookSources: List<BookSourcePart>) = bookSourceDao.upOrder(bookSources)

    override fun upGroup(bookSources: List<BookSourcePart>) = bookSourceDao.upGroup(bookSources)

    override fun allCount(): Int = bookSourceDao.allCount()

    override fun getByGroup(group: String): List<BookSource> = bookSourceDao.getByGroup(group)

    override fun getEnabledByGroup(group: String): List<BookSource> =
        bookSourceDao.getEnabledByGroup(group)

    override val minOrder: Int get() = bookSourceDao.minOrder

    override val maxOrder: Int get() = bookSourceDao.maxOrder

    override val noGroup: List<BookSource> get() = bookSourceDao.noGroup

    override val allDisabled: List<BookSource> get() = bookSourceDao.allDisabled

    override val allLogin: List<BookSource> get() = bookSourceDao.allLogin

    override val allNoGroup: List<BookSource> get() = bookSourceDao.allNoGroup

    override val allEnabledExplore: List<BookSource> get() = bookSourceDao.allEnabledExplore

    override val allDisabledExplore: List<BookSource> get() = bookSourceDao.allDisabledExplore

    override fun groupSearch(searchKey: String): List<BookSource> =
        bookSourceDao.groupSearch(searchKey)

    override fun enable(enable: Boolean, bookSources: List<BookSourcePart>) =
        bookSourceDao.enable(enable, bookSources)

    override fun enableExplore(enable: Boolean, bookSources: List<BookSourcePart>) =
        bookSourceDao.enableExplore(enable, bookSources)
}

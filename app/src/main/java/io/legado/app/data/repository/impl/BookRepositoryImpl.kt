package io.legado.app.data.repository.impl

import io.legado.app.data.dao.BookDao
import io.legado.app.data.entities.Book
import io.legado.app.data.entities.BookSource
import io.legado.app.data.repository.BookRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookRepositoryImpl @Inject constructor(
    private val bookDao: BookDao
) : BookRepository {

    override fun flowByGroup(groupId: Long): Flow<List<Book>> = bookDao.flowByGroup(groupId)

    override fun flowSearch(key: String): Flow<List<Book>> = bookDao.flowSearch(key)

    override fun getBook(bookUrl: String): Book? = bookDao.getBook(bookUrl)

    override fun getBook(name: String, author: String): Book? = bookDao.getBook(name, author)

    override fun getAllUseBookSource(): List<BookSource> = bookDao.getAllUseBookSource()

    override val all: List<Book> get() = bookDao.all

    override val webBooks: List<Book> get() = bookDao.webBooks

    override val hasUpdateBooks: List<Book> get() = bookDao.hasUpdateBooks

    override val lastReadBook: Book? get() = bookDao.lastReadBook

    override val allBookCount: Int get() = bookDao.allBookCount

    override fun has(bookUrl: String): Boolean = bookDao.has(bookUrl)

    override fun insert(vararg book: Book) = bookDao.insert(*book)

    override fun update(vararg book: Book) = bookDao.update(*book)

    override fun delete(vararg book: Book) = bookDao.delete(*book)

    override fun upProgress(bookUrl: String, pos: Int) = bookDao.upProgress(bookUrl, pos)
}

package io.legado.app.data.repository

import io.legado.app.data.entities.Book
import io.legado.app.data.entities.BookSource
import kotlinx.coroutines.flow.Flow

interface BookRepository {

    fun flowByGroup(groupId: Long): Flow<List<Book>>

    fun flowSearch(key: String): Flow<List<Book>>

    fun getBook(bookUrl: String): Book?

    fun getBook(name: String, author: String): Book?

    fun getAllUseBookSource(): List<BookSource>

    val all: List<Book>

    val webBooks: List<Book>

    val hasUpdateBooks: List<Book>

    val lastReadBook: Book?

    val allBookCount: Int

    fun has(bookUrl: String): Boolean

    fun insert(vararg book: Book)

    fun update(vararg book: Book)

    fun delete(vararg book: Book)

    fun upProgress(bookUrl: String, pos: Int)
}

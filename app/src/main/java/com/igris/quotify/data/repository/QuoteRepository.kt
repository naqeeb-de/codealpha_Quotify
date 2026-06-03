// ─── data/repository/QuoteRepository.kt ──────────────────────────────────────
package com.igris.quotify.data.repository

import com.igris.quotify.data.api.QuotableApi
import com.igris.quotify.data.local.QuoteDao
import com.igris.quotify.data.local.QuoteEntity
import javax.inject.Inject
import javax.inject.Singleton

data class Quote(val content: String, val author: String)

// Hardcoded fallback — shown only if DB is empty AND no network
val FALLBACK_QUOTES = listOf(
    Quote("The only way to do great work is to love what you do.", "Steve Jobs"),
    Quote("In the middle of every difficulty lies opportunity.", "Albert Einstein"),
    Quote("It does not matter how slowly you go as long as you do not stop.", "Confucius"),
    Quote("Life is what happens when you're busy making other plans.", "John Lennon"),
    Quote("The future belongs to those who believe in the beauty of their dreams.", "Eleanor Roosevelt"),
    Quote("Strive not to be a success, but rather to be of value.", "Albert Einstein"),
    Quote("You miss 100% of the shots you don't take.", "Wayne Gretzky"),
    Quote("Whether you think you can or think you can't, you're right.", "Henry Ford"),
    Quote("The best time to plant a tree was 20 years ago. The second best time is now.", "Chinese Proverb"),
    Quote("An unexamined life is not worth living.", "Socrates"),
)

sealed class QuoteResult {
    data class Success(val quote: Quote, val isFromCache: Boolean = false) : QuoteResult()
    data class Error(val message: String, val fallback: Quote? = null) : QuoteResult()
}

@Singleton
class QuoteRepository @Inject constructor(
    private val api: QuotableApi,
    private val dao: QuoteDao
) {

    // Called on app start / refresh: fetch a batch from network and cache it
    suspend fun fetchAndCacheBatch(): Result<Unit> = runCatching {
        val quotes = api.getQuotes()   // returns List<QuoteDto> directly
        val entities = quotes
            .filter { it.content.isNotBlank() && it.author.isNotBlank() }
            .map { QuoteEntity(id = it.content.hashCode().toString(), content = it.content, author = it.author) }
        if (entities.isNotEmpty()) dao.insertAll(entities)
    }

    // Get a random quote — DB first, fallback to hardcoded list
    suspend fun getRandomQuote(): QuoteResult {
        val entity = dao.getRandom()
        return if (entity != null) {
            QuoteResult.Success(
                quote = Quote(entity.content, entity.author),
                isFromCache = true
            )
        } else {
            val fallback = FALLBACK_QUOTES.random()
            QuoteResult.Error(
                message = "No cached quotes yet.",
                fallback = fallback
            )
        }
    }

    suspend fun getCachedCount(): Int = dao.count()
}
package com.igris.quotify.data.local
 
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
 
@Dao
interface QuoteDao {
 
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(quotes: List<QuoteEntity>)
 
    @Query("SELECT * FROM quotes ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandom(): QuoteEntity?
 
    @Query("SELECT COUNT(*) FROM quotes")
    suspend fun count(): Int
 
    @Query("DELETE FROM quotes")
    suspend fun clearAll()
}
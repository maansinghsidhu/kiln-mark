package com.northfield.kilnmark.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface KilnMarkDao {
    @Query("SELECT * FROM thrift_finds ORDER BY updatedAtMillis DESC")
    fun observeFinds(): Flow<List<ThriftFindEntity>>

    @Query("SELECT * FROM thrift_finds ORDER BY updatedAtMillis DESC")
    suspend fun getAllFindsOnce(): List<ThriftFindEntity>

    @Query("SELECT * FROM thrift_finds ORDER BY updatedAtMillis DESC LIMIT 1")
    suspend fun getLatestFindOnce(): ThriftFindEntity?

    @Upsert
    suspend fun upsertFind(entity: ThriftFindEntity)

    @Upsert
    suspend fun upsertFinds(entities: List<ThriftFindEntity>)

    @Query("DELETE FROM thrift_finds WHERE id = :id")
    suspend fun deleteFindById(id: String)

    @Query("SELECT * FROM maker_bookmarks ORDER BY createdAtMillis DESC")
    fun observeBookmarks(): Flow<List<MakerBookmarkEntity>>

    @Query("SELECT * FROM maker_bookmarks ORDER BY createdAtMillis DESC")
    suspend fun getAllBookmarksOnce(): List<MakerBookmarkEntity>

    @Upsert
    suspend fun upsertBookmark(entity: MakerBookmarkEntity)

    @Query("DELETE FROM maker_bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: String)

    @Query("SELECT * FROM estate_lots ORDER BY updatedAtMillis DESC")
    fun observeEstateLots(): Flow<List<EstateLotEntity>>

    @Query("SELECT * FROM estate_lots ORDER BY updatedAtMillis DESC")
    suspend fun getAllEstateLotsOnce(): List<EstateLotEntity>

    @Upsert
    suspend fun upsertEstateLot(entity: EstateLotEntity)

    @Query("DELETE FROM estate_lots WHERE id = :id")
    suspend fun deleteEstateLotById(id: String)
}

@Database(
    entities = [
        ThriftFindEntity::class,
        MakerBookmarkEntity::class,
        EstateLotEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class KilnMarkDatabase : RoomDatabase() {
    abstract fun kilnMarkDao(): KilnMarkDao
}

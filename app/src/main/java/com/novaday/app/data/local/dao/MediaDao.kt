package com.novaday.app.data.local.dao

import androidx.room.*
import com.novaday.app.data.local.entity.MediaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaDao {

    @Query("SELECT * FROM medias WHERE parentId = :parentId AND parentType = :parentType ORDER BY createdAt ASC")
    fun getMediasByParent(parentId: Long, parentType: String): Flow<List<MediaEntity>>

    /** Tous les médias — utilisé dans le combine() du dashboard */
    @Query("SELECT * FROM medias ORDER BY createdAt ASC")
    fun getAllMedias(): Flow<List<MediaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(media: MediaEntity): Long

    @Query("DELETE FROM medias WHERE id = :id")
    suspend fun deleteMedia(id: Long)

    @Query("SELECT path FROM medias WHERE parentId = :parentId AND parentType = :parentType")
    suspend fun getPathsByParent(parentId: Long, parentType: String): List<String>
}
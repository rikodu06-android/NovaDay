package com.novaday.app.data.local.dao

import androidx.room.*
import com.novaday.app.data.local.entity.AudioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AudioDao {

    @Query("SELECT * FROM audios WHERE parentId = :parentId AND parentType = :parentType ORDER BY createdAt DESC")
    fun getAudiosByParent(parentId: Long, parentType: String): Flow<List<AudioEntity>>

    @Query("SELECT * FROM audios ORDER BY createdAt DESC")
    fun getAllAudios(): Flow<List<AudioEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAudio(audio: AudioEntity): Long

    @Query("DELETE FROM audios WHERE id = :id")
    suspend fun deleteAudioById(id: Long)

    @Query("SELECT * FROM audios WHERE id = :id")
    suspend fun getAudioById(id: Long): AudioEntity?
}

package com.novaday.app.data.local.dao

import androidx.room.*
import com.novaday.app.data.local.entity.NoteTexteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteTexteDao {

    @Query("SELECT * FROM notes_texte ORDER BY createdAt ASC")
    fun getAllNoteTextes(): Flow<List<NoteTexteEntity>>

    @Query("SELECT * FROM notes_texte WHERE parentId = :parentId AND parentType = :parentType ORDER BY createdAt ASC")
    fun getNotesByParent(parentId: Long, parentType: String): Flow<List<NoteTexteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteTexteEntity): Long

    @Query("UPDATE notes_texte SET contenu = :contenu WHERE id = :id")
    suspend fun updateNoteContenu(id: Long, contenu: String)

    @Query("DELETE FROM notes_texte WHERE id = :id")
    suspend fun deleteNote(id: Long)

    @Query("DELETE FROM notes_texte WHERE parentId = :parentId AND parentType = :parentType")
    suspend fun deleteNotesByParent(parentId: Long, parentType: String)
}

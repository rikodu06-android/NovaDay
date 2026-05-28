package com.novaday.app.data.local.dao

import androidx.room.*
import com.novaday.app.data.local.entity.ListeChoixItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ListeChoixDao {

    @Query("SELECT * FROM liste_choix_items WHERE parentId = :parentId AND parentType = :parentType ORDER BY ordre ASC")
    fun getItemsByParent(parentId: Long, parentType: String): Flow<List<ListeChoixItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ListeChoixItemEntity): Long

    @Query("UPDATE liste_choix_items SET coche = :coche WHERE id = :id")
    suspend fun updateCoche(id: Long, coche: Boolean)

    /** Modifier le texte d'un item existant */
    @Query("UPDATE liste_choix_items SET libelle = :libelle WHERE id = :id")
    suspend fun updateLibelle(id: Long, libelle: String)

    @Query("DELETE FROM liste_choix_items WHERE id = :id")
    suspend fun deleteItem(id: Long)

    @Query("SELECT * FROM liste_choix_items ORDER BY ordre ASC")
    fun getAllItems(): Flow<List<ListeChoixItemEntity>>
}

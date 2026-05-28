package com.novaday.app.data.local.dao

import androidx.room.*
import com.novaday.app.data.local.entity.ObjectifEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ObjectifDao {

    @Query("SELECT * FROM objectifs ORDER BY createdAt DESC")
    fun getAllObjectifs(): Flow<List<ObjectifEntity>>

    @Query("SELECT * FROM objectifs WHERE projetId = :projetId ORDER BY createdAt DESC")
    fun getObjectifsByProjet(projetId: Long): Flow<List<ObjectifEntity>>

    @Query("SELECT * FROM objectifs WHERE id = :id")
    fun getObjectifByIdFlow(id: Long): Flow<ObjectifEntity?>

    @Query("SELECT * FROM objectifs WHERE id = :id")
    suspend fun getObjectifById(id: Long): ObjectifEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertObjectif(objectif: ObjectifEntity): Long

    @Query("UPDATE objectifs SET statut = :statut WHERE id = :id")
    suspend fun updateStatut(id: Long, statut: String)

    @Query("DELETE FROM objectifs WHERE id = :id")
    suspend fun deleteObjectifById(id: Long)

    @Query("UPDATE objectifs SET titre = :titre WHERE id = :id")
    suspend fun updateTitre(id: Long, titre: String)

    @Query("UPDATE objectifs SET description = :description WHERE id = :id")
    suspend fun updateDescription(id: Long, description: String)

    @Query("UPDATE objectifs SET urgence = :urgence WHERE id = :id")
    suspend fun updateUrgence(id: Long, urgence: String)

    @Query("UPDATE objectifs SET dateEcheance = :dateEcheance WHERE id = :id")
    suspend fun updateEcheance(id: Long, dateEcheance: Long?)
}
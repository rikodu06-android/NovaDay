package com.novaday.app.data.local.dao

import androidx.room.*
import com.novaday.app.data.local.entity.ProjetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjetDao {

    @Query("SELECT * FROM projets ORDER BY createdAt DESC")
    fun getAllProjets(): Flow<List<ProjetEntity>>

    @Query("SELECT * FROM projets WHERE id = :id")
    fun getProjetByIdFlow(id: Long): Flow<ProjetEntity?>

    @Query("SELECT * FROM projets WHERE id = :id")
    suspend fun getProjetById(id: Long): ProjetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjet(projet: ProjetEntity): Long

    @Update
    suspend fun updateProjet(projet: ProjetEntity)

    @Query("UPDATE projets SET statut = :statut WHERE id = :id")
    suspend fun updateStatut(id: Long, statut: String)

    @Query("DELETE FROM projets WHERE id = :id")
    suspend fun deleteProjetById(id: Long)

    @Query("UPDATE projets SET titre = :titre WHERE id = :id")
    suspend fun updateTitre(id: Long, titre: String)

    @Query("UPDATE projets SET description = :description WHERE id = :id")
    suspend fun updateDescription(id: Long, description: String)

    @Query("UPDATE projets SET urgence = :urgence WHERE id = :id")
    suspend fun updateUrgence(id: Long, urgence: String)

    @Query("UPDATE projets SET dateEcheance = :dateEcheance WHERE id = :id")
    suspend fun updateEcheance(id: Long, dateEcheance: Long?)
}
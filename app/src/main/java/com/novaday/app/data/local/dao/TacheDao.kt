package com.novaday.app.data.local.dao

import androidx.room.*
import com.novaday.app.data.local.entity.TacheEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TacheDao {

    @Query("SELECT * FROM taches ORDER BY createdAt DESC")
    fun getAllTaches(): Flow<List<TacheEntity>>

    @Query("SELECT * FROM taches WHERE objectifId = :objectifId ORDER BY createdAt DESC")
    fun getTachesByObjectif(objectifId: Long): Flow<List<TacheEntity>>

    @Query("""
        SELECT t.* FROM taches t
        INNER JOIN objectifs o ON t.objectifId = o.id
        WHERE o.projetId = :projetId
        ORDER BY t.createdAt DESC
    """)
    fun getTachesByProjet(projetId: Long): Flow<List<TacheEntity>>

    /** Flux réactif pour l'écran TacheScreen (Niveau 3) */
    @Query("SELECT * FROM taches WHERE id = :tacheId")
    fun getTacheByIdFlow(tacheId: Long): Flow<TacheEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTache(tache: TacheEntity): Long

    @Query("UPDATE taches SET completed = :completed WHERE id = :id")
    suspend fun updateTacheCompleted(id: Long, completed: Boolean)

    @Query("UPDATE taches SET statut = :statut WHERE id = :id")
    suspend fun updateStatut(id: Long, statut: String)

    @Query("DELETE FROM taches WHERE id = :id")
    suspend fun deleteTacheById(id: Long)

    @Query("UPDATE taches SET titre = :titre WHERE id = :id")
    suspend fun updateTitre(id: Long, titre: String)

    @Query("UPDATE taches SET description = :description WHERE id = :id")
    suspend fun updateDescription(id: Long, description: String)

    @Query("UPDATE taches SET urgence = :urgence WHERE id = :id")
    suspend fun updateUrgence(id: Long, urgence: String)

    @Query("UPDATE taches SET dateEcheance = :dateEcheance WHERE id = :id")
    suspend fun updateEcheance(id: Long, dateEcheance: Long?)

    @Query("UPDATE taches SET cloture = 1 WHERE id = :id")
    suspend fun cloturerTache(id: Long)
}

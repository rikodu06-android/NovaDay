package com.novaday.app.data.local.dao

import androidx.room.*
import com.novaday.app.data.local.entity.ValeurNumeriqueEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ValeurNumeriqueDao {

    @Query("SELECT * FROM valeurs_numeriques WHERE parentId = :parentId AND parentType = :parentType ORDER BY createdAt ASC")
    fun getValeursByParent(parentId: Long, parentType: String): Flow<List<ValeurNumeriqueEntity>>

    @Query("SELECT SUM(valeur) FROM valeurs_numeriques")
    fun getTotalGlobal(): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertValeur(valeur: ValeurNumeriqueEntity): Long

    @Query("DELETE FROM valeurs_numeriques WHERE id = :id")
    suspend fun deleteValeur(id: Long)

    @Query("SELECT * FROM valeurs_numeriques ORDER BY createdAt DESC")
    fun getAllValeurs(): Flow<List<ValeurNumeriqueEntity>>
}
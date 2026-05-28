package com.novaday.app.data.local.dao

import androidx.room.*
import com.novaday.app.data.local.entity.CategorieEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategorieDao {

    @Query("SELECT * FROM categories ORDER BY predefined DESC, nom ASC")
    fun getAllCategories(): Flow<List<CategorieEntity>>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getCategorieById(id: Long): CategorieEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategorie(categorie: CategorieEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(categories: List<CategorieEntity>)

    @Query("DELETE FROM categories WHERE id = :id AND predefined = 0")
    suspend fun deleteCategorie(id: Long)
}
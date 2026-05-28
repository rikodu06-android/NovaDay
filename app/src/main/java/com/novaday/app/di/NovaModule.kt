package com.novaday.app.di

import android.content.Context
import androidx.room.Room
import com.novaday.app.data.local.NovaDatabase
import com.novaday.app.data.local.NovaDatabase.Companion.MIGRATION_1_2
import com.novaday.app.data.local.NovaDatabase.Companion.MIGRATION_2_3
import com.novaday.app.data.local.dao.*
import com.novaday.app.data.repository.NovaRepositoryImpl
import com.novaday.app.domain.repository.NovaRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NovaDatabase =
        Room.databaseBuilder(context, NovaDatabase::class.java, "novaday.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()

    @Provides fun provideProjetDao(db: NovaDatabase): ProjetDao                   = db.projetDao()
    @Provides fun provideObjectifDao(db: NovaDatabase): ObjectifDao               = db.objectifDao()
    @Provides fun provideTacheDao(db: NovaDatabase): TacheDao                     = db.tacheDao()
    @Provides fun provideCategorieDao(db: NovaDatabase): CategorieDao             = db.categorieDao()
    @Provides fun provideMediaDao(db: NovaDatabase): MediaDao                     = db.mediaDao()
    @Provides fun provideListeChoixDao(db: NovaDatabase): ListeChoixDao           = db.listeChoixDao()
    @Provides fun provideNoteTexteDao(db: NovaDatabase): NoteTexteDao             = db.noteTexteDao()
    @Provides fun provideValeurNumeriqueDao(db: NovaDatabase): ValeurNumeriqueDao = db.valeurNumeriqueDao()
    @Provides fun provideAudioDao(db: NovaDatabase): AudioDao                     = db.audioDao()  // ← NOUVEAU
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindNovaRepository(impl: NovaRepositoryImpl): NovaRepository
}

package com.novaday.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.novaday.app.data.local.dao.*
import com.novaday.app.data.local.entity.*

@Database(
    entities = [
        ProjetEntity::class,
        ObjectifEntity::class,
        TacheEntity::class,
        CategorieEntity::class,
        MediaEntity::class,
        ListeChoixItemEntity::class,
        NoteTexteEntity::class,
        ValeurNumeriqueEntity::class,
        AudioEntity::class          // ← NOUVEAU v3
    ],
    version = 3,
    exportSchema = false
)
abstract class NovaDatabase : RoomDatabase() {
    abstract fun projetDao(): ProjetDao
    abstract fun objectifDao(): ObjectifDao
    abstract fun tacheDao(): TacheDao
    abstract fun categorieDao(): CategorieDao
    abstract fun mediaDao(): MediaDao
    abstract fun listeChoixDao(): ListeChoixDao
    abstract fun noteTexteDao(): NoteTexteDao
    abstract fun valeurNumeriqueDao(): ValeurNumeriqueDao
    abstract fun audioDao(): AudioDao                   // ← NOUVEAU v3

    companion object {
        /**
         * Migration v1 → v2 : colonnes + nouvelles tables
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE projets ADD COLUMN urgence TEXT NOT NULL DEFAULT 'FAIBLE'")
                db.execSQL("ALTER TABLE projets ADD COLUMN statut TEXT NOT NULL DEFAULT 'DEBUT'")
                db.execSQL("ALTER TABLE projets ADD COLUMN categorieId INTEGER")
                db.execSQL("ALTER TABLE projets ADD COLUMN dateEcheance INTEGER")
                db.execSQL("ALTER TABLE projets ADD COLUMN photoCouverturePath TEXT")
                db.execSQL("ALTER TABLE projets ADD COLUMN cloture INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE objectifs ADD COLUMN urgence TEXT NOT NULL DEFAULT 'FAIBLE'")
                db.execSQL("ALTER TABLE objectifs ADD COLUMN statut TEXT NOT NULL DEFAULT 'DEBUT'")
                db.execSQL("ALTER TABLE objectifs ADD COLUMN categorieId INTEGER")
                db.execSQL("ALTER TABLE objectifs ADD COLUMN dateEcheance INTEGER")
                db.execSQL("ALTER TABLE objectifs ADD COLUMN photoCouverturePath TEXT")
                db.execSQL("ALTER TABLE objectifs ADD COLUMN cloture INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE taches ADD COLUMN urgence TEXT NOT NULL DEFAULT 'FAIBLE'")
                db.execSQL("ALTER TABLE taches ADD COLUMN statut TEXT NOT NULL DEFAULT 'DEBUT'")
                db.execSQL("ALTER TABLE taches ADD COLUMN categorieId INTEGER")
                db.execSQL("ALTER TABLE taches ADD COLUMN dateEcheance INTEGER")
                db.execSQL("ALTER TABLE taches ADD COLUMN photoCouverturePath TEXT")
                db.execSQL("ALTER TABLE taches ADD COLUMN cloture INTEGER NOT NULL DEFAULT 0")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS categories (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        nom TEXT NOT NULL,
                        couleurHex TEXT NOT NULL,
                        emoji TEXT NOT NULL DEFAULT '',
                        predefined INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL
                    )
                """)
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS medias (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        parentId INTEGER NOT NULL,
                        parentType TEXT NOT NULL,
                        type TEXT NOT NULL,
                        path TEXT NOT NULL,
                        nom TEXT NOT NULL DEFAULT '',
                        createdAt INTEGER NOT NULL
                    )
                """)
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS liste_choix_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        parentId INTEGER NOT NULL,
                        parentType TEXT NOT NULL,
                        libelle TEXT NOT NULL,
                        coche INTEGER NOT NULL DEFAULT 0,
                        ordre INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL
                    )
                """)
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS notes_texte (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        parentId INTEGER NOT NULL,
                        parentType TEXT NOT NULL,
                        contenu TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                """)
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS valeurs_numeriques (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        parentId INTEGER NOT NULL,
                        parentType TEXT NOT NULL,
                        label TEXT NOT NULL,
                        valeur REAL NOT NULL,
                        unite TEXT NOT NULL DEFAULT '',
                        createdAt INTEGER NOT NULL
                    )
                """)
                val now = System.currentTimeMillis()
                db.execSQL("INSERT INTO categories (nom, couleurHex, emoji, predefined, createdAt) VALUES ('Travail', '#7B61FF', '💼', 1, $now)")
                db.execSQL("INSERT INTO categories (nom, couleurHex, emoji, predefined, createdAt) VALUES ('Perso', '#FF6BB5', '🌟', 1, $now)")
                db.execSQL("INSERT INTO categories (nom, couleurHex, emoji, predefined, createdAt) VALUES ('Maison', '#43E97B', '🏠', 1, $now)")
                db.execSQL("INSERT INTO categories (nom, couleurHex, emoji, predefined, createdAt) VALUES ('Santé', '#4FACFE', '❤️', 1, $now)")
            }
        }

        /**
         * Migration v2 → v3 : table audios
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS audios (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        parentId INTEGER NOT NULL,
                        parentType TEXT NOT NULL,
                        path TEXT NOT NULL,
                        nom TEXT NOT NULL DEFAULT '',
                        durationMs INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL
                    )
                """)
            }
        }
    }
}

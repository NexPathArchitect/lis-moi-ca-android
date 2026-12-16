package com.lismoica.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        Categorie::class,
        ProduitReference::class,
        IngredientReference::class,
        Medicament::class,
        Lecture::class,
        Prise::class,
    ],
    version = 2,
    exportSchema = false,
)
@TypeConverters(TypeNumeroConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun categorieDao(): CategorieDao
    abstract fun produitReferenceDao(): ProduitReferenceDao
    abstract fun medicamentDao(): MedicamentDao
    abstract fun lectureDao(): LectureDao
    abstract fun priseDao(): PriseDao

    companion object {
        const val NOM_BD = "lismoica.db"

        /**
         * Migration 1 → 2 : ajoute la table `Prise` et son index sans supprimer
         * les données existantes. La clé étrangère réclame la CASCADE sur Medicament.
         */
        internal val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `Prise` (" +
                        "`id` INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT, " +
                        "`medicamentId` INTEGER NOT NULL, " +
                        "`date` INTEGER NOT NULL, " +
                        "FOREIGN KEY(`medicamentId`) REFERENCES `Medicament`(`id`) ON DELETE CASCADE)",
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_Prise_medicamentId` ON `Prise`(`medicamentId`)",
                )
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        internal val callbackParDefaut = object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                db.execSQL(
                    "INSERT INTO Categorie (nom) VALUES ('Médicament'), ('Courrier'), ('Menu'), ('Autre')",
                )
            }
        }

        fun creer(contexte: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    contexte.applicationContext,
                    AppDatabase::class.java,
                    NOM_BD,
                )
                    .addCallback(callbackParDefaut)
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        fun creerEnMemoire(contexte: Context): AppDatabase {
            return Room.inMemoryDatabaseBuilder(contexte, AppDatabase::class.java)
                .addCallback(callbackParDefaut)
                .build()
        }
    }
}

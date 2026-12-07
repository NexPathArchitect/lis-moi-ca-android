package com.lismoica.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        Categorie::class,
        ProduitReference::class,
        IngredientReference::class,
        Medicament::class,
        Lecture::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(TypeNumeroConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun categorieDao(): CategorieDao
    abstract fun produitReferenceDao(): ProduitReferenceDao
    abstract fun medicamentDao(): MedicamentDao
    abstract fun lectureDao(): LectureDao

    companion object {
        const val NOM_BD = "lismoica.db"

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

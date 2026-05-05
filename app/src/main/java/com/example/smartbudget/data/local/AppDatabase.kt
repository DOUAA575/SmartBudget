package com.example.smartbudget.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.smartbudget.data.local.dao.CategoryDao
import com.example.smartbudget.data.local.dao.ExpenseDao
import com.example.smartbudget.data.local.entity.CategoryEntity
import com.example.smartbudget.data.local.entity.ExpenseEntity

@Database(
    entities = [ExpenseEntity::class, CategoryEntity::class],
    version = 2,          // ← incrémenté : v1 → v2
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun expenseDao(): ExpenseDao
    abstract fun categoryDao(): CategoryDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        // ─────────────────────────────────────────────────────────────────────
        // Migration v1 → v2
        // Ajout des colonnes : currency, created_at, updated_at
        //
        // Pourquoi les trois ici ?
        //   • Si la DB de l'utilisateur est encore en v1 (sans currency non plus),
        //     on ajoute les trois colonnes d'un coup.
        //   • Si currency existait déjà (schéma intermédiaire sans numéro de version),
        //     SQLite ignorera l'ALTER et Room passera quand même — mais pour être
        //     propre on l'inclut ici car la version officielle en base était 1.
        // ─────────────────────────────────────────────────────────────────────
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Colonne devise (peut déjà exister si ajoutée manuellement avant)
                runCatching {
                    db.execSQL(
                        "ALTER TABLE expenses ADD COLUMN currency TEXT NOT NULL DEFAULT 'MAD'"
                    )
                }
                // Date de création : on met le timestamp actuel pour les lignes existantes
                db.execSQL(
                    "ALTER TABLE expenses ADD COLUMN created_at INTEGER NOT NULL DEFAULT 0"
                )
                // Date de dernière modification : idem
                db.execSQL(
                    "ALTER TABLE expenses ADD COLUMN updated_at INTEGER NOT NULL DEFAULT 0"
                )
                // Remplir created_at / updated_at des lignes existantes avec leur date de dépense
                db.execSQL(
                    "UPDATE expenses SET created_at = date, updated_at = date WHERE created_at = 0"
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smartbudget_db"
                )
                    .addMigrations(MIGRATION_1_2)   // ← migration propre, pas de perte de données
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
package com.app.barsys.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.app.barsys.dao.BlogsDao
import com.app.barsys.dao.CuratedIngredientsBaseDao
import com.app.barsys.dao.CuratedIngredientsGarnishDao
import com.app.barsys.dao.CuratedIngredientsMixerDao
import com.app.barsys.dao.ExploreVideosDao
import com.app.barsys.dao.IngredientsBrandDao
import com.app.barsys.dao.MixologistsDao
import com.app.barsys.dao.PlayListRecipeDao
import com.app.barsys.dao.PlaylistDao
import com.app.barsys.dao.RecipeDao
import com.app.barsys.models.BlogsModel
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.ExploreVideoModel
import com.app.barsys.models.IngredientsBrand
import com.app.barsys.models.MixologistModel
import com.app.barsys.models.PlayListCategoryModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.AppPreferences
import kotlin.concurrent.Volatile

@Database(
    entities = [ExploreVideoModel::class, BlogsModel::class, RecipeModel::class,
        CuratedIngredientsBaseModel::class, CuratedIngredientsGarnishModel::class,
        CuratedMixersBaseModel::class, PlayListsTable::class, PlayListCategoryModel::class,
        MixologistModel::class, IngredientsBrand::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun exploreVideosDao(): ExploreVideosDao?
    abstract fun blogsDao(): BlogsDao?
    abstract fun recipeDao(): RecipeDao?
    abstract fun curatedIngredientsBaseDao(): CuratedIngredientsBaseDao?
    abstract fun curatedIngredientsGarnishDao(): CuratedIngredientsGarnishDao?
    abstract fun curatedIngredientsMixerDao(): CuratedIngredientsMixerDao?
    abstract fun playlistDao(): PlaylistDao?
    abstract fun playListRecipeDao(): PlayListRecipeDao?
    abstract fun mixologistsDao(): MixologistsDao?
    abstract fun ingredientsBrandDao(): IngredientsBrandDao?

    companion object {
        @Volatile
        private var instance: AppDatabase? = null
        fun getDatabase(context: Context): AppDatabase? {
            if (instance == null) {
                synchronized(AppDatabase::class.java) {
                    if (instance == null) {
                        instance = Room.databaseBuilder(
                            context.applicationContext,
                            AppDatabase::class.java,
                            "barsyscoaster"
                        )
                            .fallbackToDestructiveMigration()
                            .allowMainThreadQueries().build()
                    }
                }
            }
            return instance
        }

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                AppPreferences.instance.editor!!.putBoolean("callrecipe", true).apply()
                database.execSQL("ALTER TABLE receipe " + " ADD COLUMN mixTechniqueStr TEXT")
            }
        }
        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                AppPreferences.instance.editor!!.putBoolean("callrecipe", true).apply()
                database.execSQL("ALTER TABLE user_receipe " + " ADD COLUMN authorName TEXT")
            }
        }
        val MIGRATION_3_4: Migration = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                try {
                    database.execSQL("DROP TABLE IF EXISTS user_bases")
                    database.execSQL("DROP TABLE IF EXISTS user_mixers")
                    database.execSQL("DROP TABLE IF EXISTS user_brands")
                    database.execSQL(
                        "CREATE TABLE user_bases (pId INTEGER NOT NULL, name TEXT," +
                                " id INTEGER NOT NULL," +
                                " fkBrand INTEGER NOT NULL," +
                                " fkNewBrand INTEGER NOT NULL," +
                                " fkUserId INTEGER NOT NULL," +
                                " fkIngredientBase INTEGER NOT NULL," +
                                " created TEXT," +
                                " updated TEXT," +
                                " type TEXT," +
                                " PRIMARY KEY(pId))"
                    )
                    database.execSQL(
                        "CREATE TABLE user_mixers (pId INTEGER NOT NULL, name TEXT," +
                                " id INTEGER NOT NULL," +
                                " fkBrand INTEGER NOT NULL," +
                                " fkNewBrand INTEGER NOT NULL," +
                                " fkUserId INTEGER NOT NULL," +
                                " fkIngredientMixer INTEGER NOT NULL," +
                                " created TEXT," +
                                " updated TEXT," +
                                " type TEXT," +
                                " PRIMARY KEY(pId))"
                    )
                    database.execSQL(
                        "CREATE TABLE user_brands (pId INTEGER NOT NULL, name TEXT," +
                                " id INTEGER NOT NULL," +
                                " fkBrand INTEGER NOT NULL," +
                                " brandName TEXT," +
                                " fkUserId INTEGER NOT NULL," +
                                " created TEXT," +
                                " updated TEXT," +
                                " PRIMARY KEY(pId))"
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
        val MIGRATION_4_5: Migration = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                try {
                    AppPreferences.instance.editor!!.putBoolean("callingredients", true)
                        .apply()
                    database.execSQL("DROP TABLE IF EXISTS ingredients")
                    database.execSQL(
                        "CREATE TABLE ingredients (id INTEGER NOT NULL, name TEXT," +
                                " baseSponsor TEXT," +
                                " baseSponsorImage TEXT," +
                                " addedByAdminId INTEGER NOT NULL," +
                                " lastModifiedByAdminId INTEGER NOT NULL," +
                                " created TEXT," +
                                " updated TEXT," +
                                " ingredient_quantity INTEGER NOT NULL," +
                                " brand INTEGER NOT NULL," +
                                " upc_number TEXT," +
                                " PRIMARY KEY(id))"
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
        val MIGRATION_5_6: Migration = object : Migration(5, 6) {
            override fun migrate(database: SupportSQLiteDatabase) {
                try {
                    AppPreferences.instance.editor!!.putBoolean("callingredients", true)
                        .apply()
                    database.execSQL("DROP TABLE IF EXISTS ingredients")
                    database.execSQL(
                        "CREATE TABLE ingredients (id INTEGER NOT NULL, name TEXT," +
                                " baseSponsor TEXT," +
                                " baseSponsorImage TEXT," +
                                " addedByAdminId INTEGER NOT NULL," +
                                " lastModifiedByAdminId INTEGER NOT NULL," +
                                " created TEXT," +
                                " updated TEXT," +
                                " ingredient_quantity INTEGER NOT NULL," +
                                " brand INTEGER NOT NULL," +
                                " parent_ingredient_id INTEGER NOT NULL," +
                                " upc_number TEXT," +
                                " PRIMARY KEY(id))"
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
        val MIGRATION_6_7: Migration = object : Migration(6, 7) {
            override fun migrate(database: SupportSQLiteDatabase) {
                try {
                    AppPreferences.instance.editor!!.putBoolean("callrecipe", true).apply()
                    database.execSQL("ALTER TABLE 'receipe' ADD COLUMN 'about' TEXT")
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
        val MIGRATION_7_8: Migration = object : Migration(7, 8) {
            override fun migrate(database: SupportSQLiteDatabase) {
                try {
                    AppPreferences.instance.editor!!.putBoolean("callrecipe", true).apply()
                    database.execSQL("ALTER TABLE 'receipe' ADD COLUMN 'recipesIngredients' TEXT")
                    database.execSQL("ALTER TABLE 'user_receipe' ADD COLUMN 'recipesIngredients' TEXT")
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}
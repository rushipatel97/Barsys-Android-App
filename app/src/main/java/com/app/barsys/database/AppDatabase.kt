package com.app.barsys.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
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
    }
}
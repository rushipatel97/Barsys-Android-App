package com.app.barsys.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.app.barsys.dao.BarsDao
import com.app.barsys.dao.BlogsDao
import com.app.barsys.dao.BuParentIngredientDao
import com.app.barsys.dao.CuratedIngredientsBaseDao
import com.app.barsys.dao.CuratedIngredientsGarnishDao
import com.app.barsys.dao.CuratedIngredientsMixerDao
import com.app.barsys.dao.ExploreVideosDao
import com.app.barsys.dao.FavRecipeDao
import com.app.barsys.dao.FrequentlyUsedIngredientsDao
import com.app.barsys.dao.GarnishDao
import com.app.barsys.dao.GlassDao
import com.app.barsys.dao.IceDao
import com.app.barsys.dao.IngredientCountDao
import com.app.barsys.dao.IngredientsBrandDao
import com.app.barsys.dao.IngredientsDao
import com.app.barsys.dao.InterCuratedBaseDao
import com.app.barsys.dao.InterCuratedMixerDao
import com.app.barsys.dao.MixersDao
import com.app.barsys.dao.MixologistsDao
import com.app.barsys.dao.PlayListRecipeDao
import com.app.barsys.dao.PlaylistDao
import com.app.barsys.dao.PostCountDao
import com.app.barsys.dao.RecipeCountDao
import com.app.barsys.dao.RecipeDao
import com.app.barsys.dao.SearchMappingDao
import com.app.barsys.dao.StationDao
import com.app.barsys.dao.UserBaseDao
import com.app.barsys.dao.UserCuratedIngredientsBaseDao
import com.app.barsys.dao.UserCuratedIngredientsGarnishDao
import com.app.barsys.dao.UserCuratedMixerBaseDao
import com.app.barsys.dao.UserInventoryBaseDao
import com.app.barsys.dao.UserInventoryMixerDao
import com.app.barsys.dao.UserPlaylistDao
import com.app.barsys.dao.UserPlaylistRecipeDao
import com.app.barsys.dao.UserRecipeDao
import com.app.barsys.models.BarsModel
import com.app.barsys.models.BlogsModel
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.ExploreVideoModel
import com.app.barsys.models.IngredientCountModel
import com.app.barsys.models.IngredientsBrand
import com.app.barsys.models.MixologistModel
import com.app.barsys.models.PlayListCategoryModel
import com.app.barsys.models.PostCountModel
import com.app.barsys.models.RecipeCountModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.StationModel
import com.app.barsys.models.UserCuratedIngredientsBaseModel
import com.app.barsys.models.UserCuratedIngredientsGarnishModel
import com.app.barsys.models.UserCuratedMixersBaseModel
import com.app.barsys.models.UserRecipeModel
import kotlin.concurrent.Volatile

@Database(
    entities = [BuParentIngredientsModel::class, ExploreVideoModel::class, BlogsModel::class, RecipeModel::class,
        CuratedIngredientsBaseModel::class, CuratedIngredientsGarnishModel::class,
        CuratedMixersBaseModel::class, PlayListsTable::class, PlayListCategoryModel::class,
        MixologistModel::class, IngredientsBrand::class, GarnishTable::class, SearchMappingModel::class,
        MixersTable::class, IngredientsTable::class, IceModel::class, GlassModel::class,
        InterCuratedMixerMapping::class, InterCuratedBaseMapping::class, UserInventoryMixerModel::class,
        UserInventoryBaseModel::class, UserBaseModel::class, UserRecipeModel::class, UserCuratedIngredientsBaseModel::class,
        UserCuratedIngredientsGarnishModel::class, UserCuratedMixersBaseModel::class, UserPlayListRecipes::class,
        UserPlayListsTable::class, UserFavoritesModel::class, StationModel::class,
        IngredientCountModel::class, RecipeCountModel::class, PostCountModel::class, BarsModel::class
               ,FrequentlyUsedIngredientsModel::class],
    version = 11
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun exploreVideosDao(): ExploreVideosDao?
    abstract fun blogsDao(): BlogsDao?
    abstract fun barsDao(): BarsDao?
    abstract fun recipeDao(): RecipeDao?
    abstract fun curatedIngredientsBaseDao(): CuratedIngredientsBaseDao?
    abstract fun curatedIngredientsGarnishDao(): CuratedIngredientsGarnishDao?
    abstract fun curatedIngredientsMixerDao(): CuratedIngredientsMixerDao?
    abstract fun playlistDao(): PlaylistDao?
    abstract fun garnishDao(): GarnishDao?
    abstract fun searchMappingDao(): SearchMappingDao?
    abstract fun playListRecipeDao(): PlayListRecipeDao?
    abstract fun mixologistsDao(): MixologistsDao?
    abstract fun ingredientsBrandDao(): IngredientsBrandDao?

    abstract fun ingredientsDao(): IngredientsDao?

    abstract fun iceDao(): IceDao?
    abstract fun recipeCountDao(): RecipeCountDao?
    abstract fun ingredientCountDao(): IngredientCountDao?
    abstract fun postCountDao(): PostCountDao?

    abstract fun glassDao(): GlassDao?
    abstract fun mixersDao(): MixersDao?

    abstract fun interCuratedMixerDao(): InterCuratedMixerDao?

    abstract fun interCuratedBaseDao(): InterCuratedBaseDao?

    abstract fun userInventoryBaseDao(): UserInventoryBaseDao

    abstract fun userInventoryMixerDao(): UserInventoryMixerDao
    abstract fun userBaseDao(): UserBaseDao
    abstract fun stationDao(): StationDao
    abstract fun userCuratedMixerBaseDao(): UserCuratedMixerBaseDao
    abstract fun userRecipeDao(): UserRecipeDao
    abstract fun userCuratedIngredientsBaseDao(): UserCuratedIngredientsBaseDao

    abstract fun userCuratedIngredientsGarnishDao(): UserCuratedIngredientsGarnishDao

    abstract fun userPlaylistRecipeDao(): UserPlaylistRecipeDao

    abstract fun userPlaylistDao(): UserPlaylistDao

    abstract fun favRecipeDao(): FavRecipeDao

    abstract fun buParentIngredientDao(): BuParentIngredientDao
    abstract fun frequentlyUsedIngredientsDao(): FrequentlyUsedIngredientsDao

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


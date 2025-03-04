package com.app.barsys.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;


import com.app.barsys.database.IngredientsTable;
import com.app.barsys.database.MixersTable;

import java.util.ArrayList;
import java.util.List;

@Dao
public interface MixersDao {
    @Query("SELECT * FROM mixers ORDER BY name ASC")
    List<MixersTable> getAll();

    @Query("SELECT * FROM mixers WHERE id IN (:ids)")
    List<MixersTable> getAllByIds(List<Integer> ids);

    @Query("SELECT * FROM mixers WHERE name NOT In ('Soda Water', 'Tonic Water', 'Cola', 'Cranberry Juice', 'Orange Juice', 'Lemonade', 'Lime Juice', 'Sour Mix', 'Simple Syrup', 'Grenadine Syrup') ORDER BY name ASC")
    List<MixersTable> getAllExcept();

    @Query("SELECT * FROM mixers LIMIT 5")
    List<MixersTable> getHome();

    @Query("SELECT * FROM mixers ORDER BY name ASC LIMIT 50 OFFSET :offset ")
    List<MixersTable> getAllLimitNoSearch(int offset);

    @Query("SELECT * FROM mixers where name LIKE :name LIMIT 50 OFFSET :offset")
    List<MixersTable> getAllLimit(int offset, String name);

    @Query("SELECT name FROM mixers WHERE id = :id")
    String getIngredientName(int id);

    @Query("SELECT baseSponsorImage FROM mixers WHERE id = :id")
    String getIngredientImage(int id);

    @Query("SELECT * FROM mixers WHERE name = :name")
    MixersTable getIngredientsByName(String name);

    @Query("SELECT * FROM mixers WHERE id = :id")
    MixersTable getIngredientsById(int id);

    @Query("SELECT * FROM mixers WHERE parent_ingredient_id = :parent_ingredient_id")
    List<MixersTable> getIngredientsByParentId(int parent_ingredient_id);

    @Query("SELECT * FROM mixers WHERE name LIKE :name")
    List<MixersTable> getIngredientsByNames(String name);

    @Query("SELECT name FROM mixers WHERE id = :id")
    String getName(int id);

    @Query("SELECT * FROM mixers WHERE name Like :name")
    List<MixersTable> getMixers(String name);

    @Query("SELECT id FROM mixers WHERE name Like :name")
    List<Integer> getMixersIds(String name);

    @Query("SELECT id FROM mixers WHERE name = :name")
    int getIngredientIdByName(String name);

    @Query("SELECT * FROM mixers WHERE name = :name")
    MixersTable getMixerByName(String name);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(MixersTable mixersTable);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(ArrayList<MixersTable> mixersTable);

    @Query("DELETE FROM mixers")
    void deleteAll();

    @Delete
    void delete(MixersTable mixersTable);

    @Update
    void update(MixersTable mixersTable);

    @Query("SELECT * FROM mixers where REPLACE(LOWER(name), '''', '') LIKE :name")
    List<MixersTable> getAllLimit(String name);

    @Query("SELECT parent_ingredient_id FROM mixers WHERE id = :id")
    int getParentIngredientId(int id);

    @Query("SELECT parent_ingredient_id FROM mixers WHERE name = :name")
    int getParentIngredientIdByName(String name);
}

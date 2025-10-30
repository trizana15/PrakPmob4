package com.trizana.prakpmob4

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface WargaDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(warga: Warga)

    @Query("SELECT * from warga_table ORDER BY nama ASC")
    fun getAllWarga(): LiveData<List<Warga>>

    @Update
    fun update(warga: Warga)
    //
    @Delete
    fun delete(warga: Warga)

    @Query("DELETE FROM warga_table")
    fun deleteAll()
}
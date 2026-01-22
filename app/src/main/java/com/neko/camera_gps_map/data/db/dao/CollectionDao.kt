package com.neko.camera_gps_map.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.neko.camera_gps_map.data.model.CollectionModel
import kotlinx.coroutines.flow.Flow

@Dao
interface CollectionDao {
    @Upsert
    suspend fun upsertCollection(collection: CollectionModel)

    @Delete
    suspend fun deleteCollection(collection: CollectionModel)

    @Query("SELECT * FROM collection ORDER BY id DESC")
    fun getAllCollection(): Flow<List<CollectionModel>>

}
package com.neko.camera_gps_map.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.neko.camera_gps_map.data.db.dao.CollectionDao
import com.neko.camera_gps_map.data.model.CollectionModel


//@TypeConverters(value = [Converter::class])
@Database(
    entities = [CollectionModel::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract val collectionDao: CollectionDao
}

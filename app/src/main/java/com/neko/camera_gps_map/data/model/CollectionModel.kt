package com.neko.camera_gps_map.data.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.neko.camera_gps_map.common.base.AdapterEquatable

@kotlinx.parcelize.Parcelize
@Entity("collection")
data class CollectionModel(
    @PrimaryKey(autoGenerate = true) var id: Long = 0L,
    var locationName: String,
    var locationAddress: String,
    var locationLatitude: String,
    var locationLongitude: String,
    var imagePath: String
) : AdapterEquatable, Parcelable {

}
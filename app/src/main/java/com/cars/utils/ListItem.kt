package com.cars.utils

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "main")
data class ListItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int? = null,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "imageName")
    val imageName: String,

    @ColumnInfo(name = "htmlName")
    val htmlName: String,

    @ColumnInfo(name = "isfav")
    val isFav: Int,

    @ColumnInfo(name = "category")
    val category: String
)
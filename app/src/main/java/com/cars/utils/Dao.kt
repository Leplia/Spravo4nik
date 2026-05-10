package com.cars.utils

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface Dao {
    @Query("SELECT * FROM main WHERE category = :category")
    fun getItemsByCategory(category: String): Flow<List<ListItem>>

    @Query("SELECT * FROM main WHERE isfav = 1")
    fun getFavoriteItems(): Flow<List<ListItem>>
}
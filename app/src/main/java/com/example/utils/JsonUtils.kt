package com.example.utils

import com.example.model.RentalItem
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object JsonUtils {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val listType = Types.newParameterizedType(List::class.java, RentalItem::class.java)
    private val adapter = moshi.adapter<List<RentalItem>>(listType)

    fun toJson(items: List<RentalItem>): String {
        return adapter.toJson(items)
    }

    fun fromJson(json: String): List<RentalItem> {
        return try {
            adapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}

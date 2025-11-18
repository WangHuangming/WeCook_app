package com.huangming.wecook.fridge

import com.google.gson.annotations.SerializedName

data class Ingredient(
    @SerializedName("id")
    val id: Int = 0,

    @SerializedName("name")
    val name: String,

    @SerializedName("category")
    val category: String,

    @SerializedName("weightInGrams")
    val weightInGrams: Int,

    @SerializedName("purchaseDate")
    val purchaseDate: String)
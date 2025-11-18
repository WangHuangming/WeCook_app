package com.huangming.wecook.reciperepo

import com.google.gson.annotations.SerializedName

data class Recipe(

    @SerializedName("id")
    val id: Int ?=null,

    @SerializedName("title")
    val title: String,

    @SerializedName("date")
    val createdDate: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("ingredients")
    val ingredients: String,

    @SerializedName("steps")
    val steps: String

)

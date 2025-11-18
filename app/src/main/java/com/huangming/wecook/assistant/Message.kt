package com.huangming.wecook.assistant

import com.google.gson.annotations.SerializedName

data class Message(

    @SerializedName("id")
    val id: Int ?= null,

    @SerializedName("content")
    val content: String,

    @SerializedName("role")
    val role: String
)
package com.huangming.wecook.mysql

import com.huangming.wecook.assistant.ChatRequest
import com.huangming.wecook.assistant.ChatResponse
import com.huangming.wecook.assistant.Message
import com.huangming.wecook.reciperepo.Recipe

import retrofit2.Call
import retrofit2.http.*

interface WebInterface {

    //message APIs
    @GET("message")
    fun getAllMessages(): Call<List<Message>>
    @POST("message")
    fun insertMessage(@Body message: Message): Call<Int>

    @GET("message/{id}")
    fun getMessageById(@Path("id") id: Int): Call<Message>

    @PUT("message")
    fun updateMessage(@Body message: Message): Call<Void>

    @DELETE("message/{id}")
    fun deleteMessageById(@Path("id") id: Int): Call<Void>

    //recipe APIs
    @GET("recipe")
    fun getAllRecipes(): Call<List<Recipe>>

    @POST("recipe")
    fun insertRecipe(@Body recipe: Recipe): Call<Int>

    @GET("recipe")
    fun searchRecipes(
        @Query("query") query: String?,
        @Query("sort") sort: String? // NONE, TITLE, DATE
    ): Call<List<Recipe>>

    @PUT("recipe")
    fun updateRecipe(@Body recipe: Recipe): Call<Void>

    @DELETE("recipe/{id}")
    fun deleteRecipeById(@Path("id") id: Int): Call<Void>

    //llm APIs
    @POST("llm/chat")
    fun chat(@Body chatRequest: ChatRequest): Call<ChatResponse>
}


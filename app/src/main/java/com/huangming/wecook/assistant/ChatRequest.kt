package com.huangming.wecook.assistant

import com.huangming.wecook.fridge.Ingredient

data class ChatRequest(
    val messages: List<Message>,
    val ingredients: List<Ingredient>
)

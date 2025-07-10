package com.app.barsys

import java.io.Serializable

data class AIChatBotResponse(
    val userMessage: String = "",
    val imageUrl: String = "",
    val isUserMessage: Boolean = false,
    val actions: ArrayList<CocktailAction> = arrayListOf(),
    val conversation_id: String = "",
    val reply: String = "",
) : Serializable

data class CocktailAction(
    val deeplink: String, val label: String, val recipe: Recipe
) : Serializable

data class Recipe(
    val about: String,
    val description: String,
    val glass: String,
    val ice: Boolean,
    val ingredients: ArrayList<Ingredient>,
    val instructions: String,
    val mix_technique: String,
    val name: String,
    val tags: Tags
) : Serializable


data class Ingredient(
    val name: String,
    val parameters: Parameters,
    val parent: String,
    val preferred_item: String,
    val type: String,
    val volume: String,
    val volume_metric: String
) : Serializable


data class Parameters(
    val flavour: String
) : Serializable

data class Tags(
    val era: String, val flavour: String, val occasion: String, val origin: String
) : Serializable
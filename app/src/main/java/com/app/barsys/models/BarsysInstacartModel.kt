package com.app.barsys.models

data class BarsysInstacartModelForMixlist(
    val servings: Int?,
    val partner_linkback_url: String?,
    val mixlist_id: Int?
)

data class BarsysInstacartModelForRecipe(
    val servings: Int?,
    val partner_linkback_url: String?,
    val recipe_id: Int?
)
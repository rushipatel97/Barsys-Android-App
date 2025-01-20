package com.app.barsys.interfaces

import com.google.gson.JsonElement

interface ResponseInterface {
    fun success(jsonElement: JsonElement?, tag: String?)
    fun error(jsonError: String?, tag: String?) {
    }

}

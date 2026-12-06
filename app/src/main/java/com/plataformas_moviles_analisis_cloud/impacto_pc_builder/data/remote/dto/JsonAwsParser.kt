package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.reflect.TypeToken

inline fun <reified T> JsonElement?.extraerListaAws(gson: Gson = Gson()): List<T> {
    if (this == null || isJsonNull) return emptyList()
    val type = object : TypeToken<List<T>>() {}.type

    if (isJsonArray) {
        return gson.fromJson(this, type) ?: emptyList()
    }

    if (isJsonObject) {
        val obj = asJsonObject
        val clavesPosibles = listOf("Items", "items", "data", "componentes", "usuarios", "pedidos", "lista")
        for (clave in clavesPosibles) {
            if (obj.has(clave) && obj.get(clave).isJsonArray) {
                return gson.fromJson(obj.getAsJsonArray(clave), type) ?: emptyList()
            }
        }
        val primerArray = obj.entrySet().firstOrNull { it.value.isJsonArray }?.value
        if (primerArray != null) {
            return gson.fromJson(primerArray, type) ?: emptyList()
        }
    }
    return emptyList()
}
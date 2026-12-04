package com.kaio.continha

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

object Api {

    private val client = OkHttpClient()
    private val json = "application/json".toMediaType()

    fun login(email: String, senha: String): String {
        val corpo = JSONObject()
            .put("email", email)
            .put("password", senha)
            .toString()
            .toRequestBody(json)

        val req = Request.Builder()
            .url("${SupabaseConfig.URL}/auth/v1/token?grant_type=password")
            .addHeader("apikey", SupabaseConfig.ANON_KEY)
            .post(corpo)
            .build()

        client.newCall(req).execute().use { resp ->
            val texto = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) throw Exception("Login inválido")
            return JSONObject(texto).getString("access_token")
        }
    }

    fun listar(token: String): List<Lancamento> {
        val req = Request.Builder()
            .url("${SupabaseConfig.URL}/rest/v1/lancamentos?select=*,categorias(nome)&order=created_at.desc")
            .addHeader("apikey", SupabaseConfig.ANON_KEY)
            .addHeader("Authorization", "Bearer $token")
            .get()
            .build()

        client.newCall(req).execute().use { resp ->
            val texto = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) throw Exception("Erro ao buscar lançamentos")
            val arr = JSONArray(texto)
            val lista = mutableListOf<Lancamento>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val categoria = o.optJSONObject("categorias")
                lista.add(
                    Lancamento(
                        id = o.getInt("id"),
                        descricao = o.getString("descricao"),
                        valor = o.getDouble("valor"),
                        categoriaId = if (o.isNull("categoria_id")) null else o.getInt("categoria_id"),
                        categoriaNome = categoria?.getString("nome")
                    )
                )
            }
            return lista
        }
    }

    fun inserir(token: String, descricao: String, valor: Double, categoriaId: Int?) {
        val corpo = JSONObject()
            .put("descricao", descricao)
            .put("valor", valor)
        if (categoriaId != null) corpo.put("categoria_id", categoriaId)

        val req = Request.Builder()
            .url("${SupabaseConfig.URL}/rest/v1/lancamentos")
            .addHeader("apikey", SupabaseConfig.ANON_KEY)
            .addHeader("Authorization", "Bearer $token")
            .post(corpo.toString().toRequestBody(json))
            .build()

        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw Exception("Erro ao adicionar")
        }
    }

    fun apagar(token: String, id: Int) {
        val req = Request.Builder()
            .url("${SupabaseConfig.URL}/rest/v1/lancamentos?id=eq.$id")
            .addHeader("apikey", SupabaseConfig.ANON_KEY)
            .addHeader("Authorization", "Bearer $token")
            .delete()
            .build()

        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw Exception("Erro ao remover")
        }
    }

    fun listarCategorias(token: String): List<Categoria> {
        val req = Request.Builder()
            .url("${SupabaseConfig.URL}/rest/v1/categorias?select=*&order=nome.asc")
            .addHeader("apikey", SupabaseConfig.ANON_KEY)
            .addHeader("Authorization", "Bearer $token")
            .get()
            .build()

        client.newCall(req).execute().use { resp ->
            val texto = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) throw Exception("Erro ao buscar categorias")
            val arr = JSONArray(texto)
            val lista = mutableListOf<Categoria>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                lista.add(Categoria(id = o.getInt("id"), nome = o.getString("nome")))
            }
            return lista
        }
    }

    fun inserirCategoria(token: String, nome: String) {
        val corpo = JSONObject()
            .put("nome", nome)
            .toString()
            .toRequestBody(json)

        val req = Request.Builder()
            .url("${SupabaseConfig.URL}/rest/v1/categorias")
            .addHeader("apikey", SupabaseConfig.ANON_KEY)
            .addHeader("Authorization", "Bearer $token")
            .post(corpo)
            .build()

        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw Exception("Erro ao adicionar categoria")
        }
    }
}

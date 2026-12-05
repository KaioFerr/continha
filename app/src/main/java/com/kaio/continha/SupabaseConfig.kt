package com.kaio.continha

object SupabaseConfig {
    const val URL = BuildConfig.SUPABASE_URL
    const val ANON_KEY = BuildConfig.SUPABASE_ANON_KEY
}

object Sessao {
    var token: String? = null
}

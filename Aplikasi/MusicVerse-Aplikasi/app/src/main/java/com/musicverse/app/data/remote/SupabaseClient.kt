package com.musicverse.app.data.remote

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage

object SupabaseClient {
    // TODO: Replace with real credentials from local.properties or environment variables
    private const val SUPABASE_URL = "https://jvmkbstukxgshernkfax.supabase.co"
    private const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Imp2bWtic3R1a3hnc2hlcm5rZmF4Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODE2MzMwNDcsImV4cCI6MjA5NzIwOTA0N30.HpdV0GFJJlN31k9GECRrATSE2ZTQ9Mj9_0w0dY-exUU"

    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_ANON_KEY
    ) {
        install(Auth)
        install(Postgrest)
        install(Storage)
        install(Realtime)
    }
}

package com.taskalarm.app.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage

object SupabaseClient {

    val client: SupabaseClient = createSupabaseClient(
        supabaseUrl = "https://agqvgatsnsltffqcoeae.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImFncXZnYXRzbnNsdGZmcWNvZWFlIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzkwNjY4NjcsImV4cCI6MjA5NDY0Mjg2N30.ypQmn8BM9KrCjDhslBv4ihi9RGde3DpWmxenEGtIF8I"
    ) {
        install(Auth)
        install(Postgrest)
        install(Storage)
        install(Realtime)
    }
}

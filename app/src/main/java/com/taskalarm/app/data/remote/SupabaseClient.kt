package com.taskalarm.app.data.remote

import android.content.Context
import android.util.Log
import io.github.jan.supabase.SupabaseClient as LibSupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage
import org.xmlpull.v1.XmlPullParser
import com.taskalarm.app.R

// Singleton to initialize and hold Supabase client
object SupabaseClient {

    lateinit var client: LibSupabaseClient
        private set

    private var isInitialized = false

    // Initialize Supabase configuration from XML file
    fun initialize(context: Context) {
        if (isInitialized) return

        var url = ""
        var key = ""

        try {
            val parser = context.resources.getXml(R.xml.supabase_config)
            var eventType = parser.eventType
            var currentTag: String? = null

            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    currentTag = parser.name
                } else if (eventType == XmlPullParser.TEXT) {
                    val text = parser.text
                    if (text != null) {
                        if (currentTag == "url") {
                            url += text
                        } else if (currentTag == "key") {
                            key += text
                        }
                    }
                } else if (eventType == XmlPullParser.END_TAG) {
                    currentTag = null
                }
                eventType = parser.next()
            }
            url = url.trim()
            key = key.trim()
        } catch (e: Exception) {
            Log.e("SupabaseClient", "Failed to parse supabase_config.xml", e)
        }

        // Use fallback placeholders if credentials are missing
        if (url.isEmpty() || url.contains("YOUR_SUPABASE")) {
            url = "https://placeholder.supabase.co"
        }
        if (key.isEmpty() || key.contains("YOUR_SUPABASE")) {
            key = "placeholder_key"
        }

        // Create Supabase client with features installed
        client = createSupabaseClient(
            supabaseUrl = url,
            supabaseKey = key
        ) {
            install(Auth)
            install(Postgrest)
            install(Storage)
            install(Realtime)
        }

        isInitialized = true
    }
}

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

object SupabaseClient {

    lateinit var client: LibSupabaseClient
        private set

    private var isInitialized = false

    fun initialize(context: Context) {
        if (isInitialized) return

        var url = ""
        var key = ""

        try {
            val parser = context.resources.getXml(R.xml.supabase_config)
            var eventType = parser.eventType
            var currentTag: String? = null

            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        currentTag = parser.name
                    }
                    XmlPullParser.TEXT -> {
                        val text = parser.text
                        if (text != null) {
                            when (currentTag) {
                                "url" -> url += text
                                "key" -> key += text
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        currentTag = null
                    }
                }
                eventType = parser.next()
            }
            url = url.trim()
            key = key.trim()
        } catch (e: Exception) {
            Log.e("SupabaseClient", "Failed to parse supabase_config.xml", e)
        }

        Log.d("SupabaseClient", "Loaded URL length: ${url.length}, Key length: ${key.length}")

        if (url.isEmpty()) url = "https://placeholder.supabase.co"
        if (key.isEmpty()) key = "placeholder_key"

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

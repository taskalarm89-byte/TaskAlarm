package com.taskalarm.app.data.remote

import android.content.Context
import android.util.Log
import com.taskalarm.app.R
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage
import org.xmlpull.v1.XmlPullParser

object SupabaseClient {

    private const val TAG = "SupabaseClient"

    private var _client: SupabaseClient? = null

    val client: SupabaseClient
        get() = _client ?: throw IllegalStateException(
            "SupabaseClient is not initialized. Call SupabaseClient.initialize(context) during application startup."
        )

    val isInitialized: Boolean
        get() = _client != null

    /**
     * Initializes the Supabase client by loading API credentials from an XML document
     * associated with the app at runtime.
     */
    fun initialize(context: Context) {
        if (_client != null) return

        val (url, key) = loadCredentialsFromXml(context)

        require(url.isNotBlank() && key.isNotBlank()) {
            "Supabase credentials (URL/Key) could not be loaded from XML resources."
        }

        _client = createSupabaseClient(
            supabaseUrl = url,
            supabaseKey = key
        ) {
            install(Auth)
            install(Postgrest)
            install(Storage)
            install(Realtime)
        }
    }

    /**
     * Loads Supabase URL and Key at runtime from the app's XML resource files.
     * Attempts to read from res/xml/keys.xml document first, and falls back to string resources (res/values/keys.xml).
     */
    private fun loadCredentialsFromXml(context: Context): Pair<String, String> {
        // Method 1: Try reading from XML document res/xml/keys.xml
        val xmlDocCredentials = loadFromXmlDocument(context)
        if (xmlDocCredentials != null) {
            Log.d(TAG, "Loaded Supabase credentials from res/xml/keys.xml document")
            return xmlDocCredentials
        }

        // Method 2: Load from res/values/keys.xml string resources
        return try {
            val url = context.getString(R.string.supabase_url)
            val key = context.getString(R.string.supabase_key)
            Log.d(TAG, "Loaded Supabase credentials from res/values/keys.xml string resources")
            Pair(url, key)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load credentials from string resources XML: ${e.message}")
            Pair("", "")
        }
    }

    private fun loadFromXmlDocument(context: Context): Pair<String, String>? {
        return try {
            val parser = context.resources.getXml(R.xml.keys)
            var url = ""
            var key = ""
            var eventType = parser.eventType
            var currentKeyName: String? = null

            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG && parser.name == "key") {
                    currentKeyName = parser.getAttributeValue(null, "name")
                    val text = parser.nextText()
                    if (currentKeyName == "supabase_url") url = text
                    if (currentKeyName == "supabase_key") key = text
                }
                eventType = parser.next()
            }

            if (url.isNotBlank() && key.isNotBlank()) {
                Pair(url, key)
            } else {
                null
            }
        } catch (_: Exception) {
            // XML file might not exist or parser error, fallback to string resources
            null
        }
    }
}

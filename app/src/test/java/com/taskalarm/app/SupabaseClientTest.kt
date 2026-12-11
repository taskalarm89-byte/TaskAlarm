package com.taskalarm.app

import com.taskalarm.app.data.remote.SupabaseClient
import org.junit.Assert.assertThrows
import org.junit.Test

class SupabaseClientTest {

    @Test
    fun clientAccess_beforeInitialization_throwsIllegalStateException() {
        if (!SupabaseClient.isInitialized) {
            assertThrows(IllegalStateException::class.java) {
                SupabaseClient.client
            }
        }
    }
}

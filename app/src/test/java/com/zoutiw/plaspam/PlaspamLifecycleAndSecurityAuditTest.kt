package com.zoutiw.plaspam

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.zoutiw.plaspam.auth.SessionCryptoHelper
import com.zoutiw.plaspam.data.remote.OperationType
import com.zoutiw.plaspam.data.remote.handleFirestoreError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PlaspamLifecycleAndSecurityAuditTest {

    @Test
    fun `verify app context and startup resources`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertNotNull(appName)
        assertTrue(appName.isNotBlank())
    }

    @Test
    fun `verify session crypto persistence roundtrip`() {
        val testUid = "audit_user_999"
        val encrypted = SessionCryptoHelper.encryptStrict(testUid)
        assertNotNull(encrypted)
        assertTrue(encrypted!!.startsWith("ENC_V2:"))
        val loaded = SessionCryptoHelper.decryptStrict(encrypted)
        assertEquals(testUid, loaded)
    }

    @Test
    fun `verify firestore error handler structure`() {
        val message = handleFirestoreError(
            exception = Exception("Permission denied"),
            operationType = OperationType.GET,
            path = "users/test"
        )
        assertNotNull(message)
        assertTrue(message.contains("\"operationType\":\"get\""))
        assertTrue(message.contains("\"path\":\"users\\/test\"") || message.contains("\"path\":\"users/test\""))
    }
}

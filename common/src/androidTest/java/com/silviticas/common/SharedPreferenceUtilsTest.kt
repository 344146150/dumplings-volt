package com.silviticas.common

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.silviticas.common.data.DEFAULT_PASSWORD_LENGTH
import com.silviticas.common.data.UserSettings
import com.silviticas.common.utils.getUserSettings
import com.silviticas.common.utils.setDefaultPasswordLength
import com.silviticas.common.utils.setDumplingsPassword
import com.silviticas.common.utils.setUserSettings
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferenceUtilsTest {

    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
    }

    @Test
    fun getDumplingsPasswordLength_test() = runBlocking {
        val result = context.getUserSettings().passwordConfig.length
        assertEquals(DEFAULT_PASSWORD_LENGTH, result)
    }

    @Test
    fun setDumplingsPasswordLength_test() = runBlocking {
        val expectedLength = 8f
        context.setDefaultPasswordLength(expectedLength)
        val result = context.getUserSettings().passwordConfig.length
        assertEquals(expectedLength, result)
    }

    @Test
    fun getDumplingsPassword() = runBlocking {
        val result = context.getUserSettings().keyPassPassword
        assertEquals(null, result)
    }

    @Test
    fun setDumplingsPassword() = runBlocking {
        val password = "hello"
        context.setDumplingsPassword(password)
//        val readAsync = async { context.getUserSettings().keyPassPassword }
//        val writeAsync = async {  context.setDumplingsPassword(password) }
//
//        readAsync.await()
//        writeAsync.await()

        val result = context.getUserSettings().keyPassPassword
        assertEquals(password, result)
    }

    @After
    fun clear() {
        runBlocking {
            context.setUserSettings(UserSettings())
        }
    }
}

package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.EchoRepository
import com.example.data.local.EchoDatabase
import com.example.data.local.SessionPreferences
import com.example.model.EmployeeStatus
import com.example.model.PersonaRole
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: EchoDatabase
    private lateinit var repository: EchoRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, EchoDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = EchoRepository(
            dao = db.echoDao(),
            sessionPreferences = SessionPreferences(context)
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `read string from context`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("Project Echo", appName)
    }

    @Test
    fun `unapproved employee cannot sign in before admin approval`() = runTest {
        val result = repository.authenticateWithWorkmailAndPasskey(
            role = PersonaRole.EMPLOYEE,
            workmail = "unknown@nexatech.io",
            passkey = "TEST-1234",
            rememberMe = true
        )
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message.orEmpty().contains("not approved by an Admin"))
    }

    @Test
    fun `admin demo login succeeds directly and unlocks approved employees`() = runTest {
        val adminResult = repository.authenticateWithWorkmailAndPasskey(
            role = PersonaRole.ADMIN,
            workmail = "demo@gmail.com",
            passkey = "Admin",
            rememberMe = true
        )
        assertTrue(adminResult.isSuccess)
        assertEquals(PersonaRole.ADMIN, adminResult.getOrNull()?.role)

        repository.addAuthorizedEmployee(
            email = "alex.chen@nexatech.io",
            fullName = "Alex Chen",
            teamName = "Platform Engineering",
            roleTitle = "Engineer",
            passkey = "ECHO-9911",
            status = EmployeeStatus.ACTIVE
        )

        repository.signOut()
        assertNull(repository.activeSession.first())

        val empBadPass = repository.authenticateWithWorkmailAndPasskey(
            role = PersonaRole.EMPLOYEE,
            workmail = "alex.chen@nexatech.io",
            passkey = "WRONG",
            rememberMe = false
        )
        assertTrue(empBadPass.isFailure)

        val empGood = repository.authenticateWithWorkmailAndPasskey(
            role = PersonaRole.EMPLOYEE,
            workmail = "alex.chen@nexatech.io",
            passkey = "ECHO-9911",
            rememberMe = true
        )
        assertTrue(empGood.isSuccess)
        assertEquals("Alex Chen", empGood.getOrNull()?.displayName)
    }
}

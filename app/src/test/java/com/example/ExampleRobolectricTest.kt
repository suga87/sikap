package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("SIKAP", appName)
  }

  @Test
  fun `student character level calculations`() {
    val student = com.example.data.model.Student(
        nisn = "1001",
        name = "Ahmad Pratama",
        className = "7A",
        positivePoints = 150,
        violationPoints = 10,
        redeemedPoints = 0,
        currentPoints = 140
    )
    assertEquals(140, student.currentPoints)
    assertEquals("Bintang Perak (Siswa Berbudi)", student.characterLevel)
  }
}

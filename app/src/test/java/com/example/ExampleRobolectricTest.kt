package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AssetDataSource
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `app name and bundled offline datasets load cleanly`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Perfect Travel", appName)

    val dataSource = AssetDataSource(context)
    val places = dataSource.getPlaces()
    val cities = dataSource.getCities()

    assertTrue("Expected at least 55 places, got ${places.size}", places.size >= 55)
    assertEquals(40, cities.size)

    val pincodeMatch = dataSource.lookupByPincode("263001")
    assertNotNull(pincodeMatch)
    assertEquals("Nainital", pincodeMatch?.city?.name)
  }
}

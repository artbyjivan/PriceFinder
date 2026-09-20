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
    assertEquals("PriceFinder", appName)
  }

  @Test
  fun `verify supported countries and regional retailer mapping`() {
    val repository = com.example.data.repository.DealRepository()
    val countries = repository.supportedCountries
    assertEquals(11, countries.size)

    val us = countries.first { it.code == "US" }
    assertEquals("USD", us.currencyCode)
    assertEquals("$", us.currencySymbol)

    val jp = countries.first { it.code == "JP" }
    assertEquals("JPY", jp.currencyCode)
    assertEquals("¥", jp.currencySymbol)

    val nepal = countries.first { it.code == "NP" }
    assertEquals("Nepal", nepal.name)
    assertEquals("NPR", nepal.currencyCode)
    assertEquals("🇳🇵", nepal.flagEmoji)
    assert(nepal.popularAppNames.contains("Daraz"))
    assert(nepal.popularAppNames.contains("SastoDeal"))

    val npRetailers = repository.getRetailersForCountry("NP")
    assert(npRetailers.any { it.name.contains("Daraz") })

    val npProducts = repository.getProductsForCountry(nepal)
    assert(npProducts.isNotEmpty())
    assert(npProducts.all { it.country.code == "NP" })
  }

  @Test
  fun `verify phone search returns smartphones and accurate 30 day price history`() = kotlinx.coroutines.runBlocking {
    val repository = com.example.data.repository.DealRepository()
    val phoneResults = repository.searchAndCompareProducts("phones")
    assert(phoneResults.isNotEmpty())
    assert(phoneResults.all { it.category == com.example.data.model.ProductCategory.SMARTPHONES })

    val iphoneResults = repository.searchAndCompareProducts("iphone")
    assert(iphoneResults.isNotEmpty())
    assert(iphoneResults.any { it.title.contains("iPhone", ignoreCase = true) })

    val firstPhone = phoneResults.first()
    assertEquals(30, firstPhone.priceHistory.size)
    assertEquals("Today", firstPhone.priceHistory.last().dateLabel)
    assertEquals("30 Days Ago", firstPhone.priceHistory.first().dateLabel)
  }
}

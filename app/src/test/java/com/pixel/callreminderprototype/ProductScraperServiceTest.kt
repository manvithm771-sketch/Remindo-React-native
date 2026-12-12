package com.pixel.callreminderprototype

import com.pixel.callreminderprototype.data.remote.api.ProductScraperService
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Test

class ProductScraperServiceTest {

    private val scraper = ProductScraperService(OkHttpClient())

    @Test
    fun parseHtmlMetadata_extractsJsonLdProductDetails() {
        val html = """
            <html>
              <head>
                <title>Fallback Title</title>
                <script type="application/ld+json">
                  {
                    "@context": "https://schema.org/",
                    "@type": "Product",
                    "name": "Sony WH-1000XM5 Wireless Headphones",
                    "image": ["https://example.com/xm5.jpg"],
                    "offers": {
                      "@type": "Offer",
                      "priceCurrency": "INR",
                      "price": "24990"
                    }
                  }
                </script>
              </head>
              <body></body>
            </html>
        """.trimIndent()

        val result = scraper.parseHtmlMetadata(
            html = html,
            url = "https://www.amazon.in/dp/B09XS7JWHH",
            storeName = "Amazon",
            fallbackTitle = "B09XS7JWHH"
        )

        assertEquals("Sony WH-1000XM5 Wireless Headphones", result.title)
        assertEquals("Amazon", result.storeName)
        assertEquals("https://example.com/xm5.jpg", result.imageUrl)
        assertEquals("24990", result.currentPrice)
        assertEquals("INR", result.currency)
    }

    @Test
    fun parseHtmlMetadata_fallsBackToOpenGraphAndHtmlRegexPrice() {
        val html = """
            <html>
              <head>
                <meta property="og:title" content="Nike Running Shoes &amp; Gear" />
                <meta property="og:image" content="https://cdn.store.com/shoe.png" />
              </head>
              <body>
                <span class="price">₹ 3,499</span>
              </body>
            </html>
        """.trimIndent()

        val result = scraper.parseHtmlMetadata(
            html = html,
            url = "https://www.myntra.com/shoes/nike/123/buy",
            storeName = "Myntra",
            fallbackTitle = "Nike Shoes"
        )

        assertEquals("Nike Running Shoes & Gear", result.title)
        assertEquals("https://cdn.store.com/shoe.png", result.imageUrl)
        assertEquals("3499", result.currentPrice)
        assertEquals("INR", result.currency)
    }
}

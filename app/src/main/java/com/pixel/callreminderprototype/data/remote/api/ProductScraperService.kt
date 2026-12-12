package com.pixel.callreminderprototype.data.remote.api

import com.google.gson.JsonElement
import com.google.gson.JsonParser
import com.pixel.callreminderprototype.domain.repository.ExtractedProductMetadata
import com.pixel.callreminderprototype.domain.usecase.OccurrenceCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductScraperService @Inject constructor(
    private val okHttpClient: OkHttpClient
) {
    suspend fun fetchProductMetadata(url: String): ExtractedProductMetadata = withContext(Dispatchers.IO) {
        val storeName = OccurrenceCalculator.inferStoreName(url)
        val fallbackTitle = OccurrenceCalculator.inferTitleFromUrl(url)

        val request = Request.Builder()
            .url(url)
            .header(
                "User-Agent",
                "Mozilla/5.0 (Linux; Android 15; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
            )
            .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
            .header("Accept-Language", "en-IN,en-US;q=0.9,en;q=0.8")
            .get()
            .build()

        val response = okHttpClient.newCall(request).execute()
        val html = response.use { res ->
            if (!res.isSuccessful) {
                throw IllegalStateException("Website returned HTTP ${res.code}")
            }
            res.body?.string().orEmpty()
        }

        if (html.isBlank()) {
            return@withContext ExtractedProductMetadata(
                url = url,
                title = fallbackTitle,
                storeName = storeName
            )
        }

        val parsed = parseHtmlMetadata(html, url, storeName, fallbackTitle)
        parsed
    }

    internal fun parseHtmlMetadata(
        html: String,
        url: String,
        storeName: String,
        fallbackTitle: String
    ): ExtractedProductMetadata {
        val ogTitle = extractMetaContent(html, "og:title")
            ?: extractMetaContent(html, "twitter:title")
            ?: extractTagTitle(html)
        val ogImage = extractMetaContent(html, "og:image")
            ?: extractMetaContent(html, "twitter:image")
        val metaPrice = extractMetaContent(html, "product:price:amount")
            ?: extractMetaContent(html, "og:price:amount")
        val metaCurrency = extractMetaContent(html, "product:price:currency")
            ?: extractMetaContent(html, "og:price:currency")

        val jsonLd = extractJsonLdProduct(html)
        val resolvedTitle = cleanText(jsonLd.title ?: ogTitle ?: fallbackTitle)
        val resolvedImage = jsonLd.imageUrl ?: ogImage?.takeIf { it.startsWith("http") }
        val rawPrice = sanitizePrice(jsonLd.price ?: metaPrice ?: extractFallbackHtmlPrice(html))
        val currency = normalizeCurrency(jsonLd.currency ?: metaCurrency ?: detectCurrencyFromHtml(html))

        return ExtractedProductMetadata(
            url = url,
            title = resolvedTitle,
            storeName = storeName,
            imageUrl = resolvedImage,
            currentPrice = rawPrice,
            currency = currency
        )
    }

    private fun extractMetaContent(html: String, propertyName: String): String? {
        val escaped = Regex.escape(propertyName)
        val patterns = listOf(
            Regex("<meta[^>]+(?:property|name)=[\"']$escaped[\"'][^>]+content=[\"']([^\"']+)[\"']", RegexOption.IGNORE_CASE),
            Regex("<meta[^>]+content=[\"']([^\"']+)[\"'][^>]+(?:property|name)=[\"']$escaped[\"']", RegexOption.IGNORE_CASE)
        )
        for (p in patterns) {
            val match = p.find(html)?.groupValues?.getOrNull(1)?.trim()
            if (!match.isNullOrBlank()) return decodeHtmlEntities(match)
        }
        return null
    }

    private fun extractTagTitle(html: String): String? {
        val match = Regex("<title[^>]*>([\\s\\S]*?)</title>", RegexOption.IGNORE_CASE).find(html)
        return match?.groupValues?.getOrNull(1)?.let { decodeHtmlEntities(it).trim() }
    }

    private data class JsonLdProduct(
        val title: String? = null,
        val imageUrl: String? = null,
        val price: String? = null,
        val currency: String? = null
    )

    private fun extractJsonLdProduct(html: String): JsonLdProduct {
        val scriptRegex = Regex(
            "<script[^>]+type=[\"']application/ld\\+json[\"'][^>]*>([\\s\\S]*?)</script>",
            RegexOption.IGNORE_CASE
        )
        for (match in scriptRegex.findAll(html)) {
            val rawJson = match.groupValues.getOrNull(1)?.trim().orEmpty()
            if (rawJson.isBlank()) continue
            try {
                val root = JsonParser.parseString(rawJson)
                val found = findProductInJson(root)
                if (found != null) return found
            } catch (_: Exception) {
                // Ignore malformed JSON-LD script block
            }
        }
        return JsonLdProduct()
    }

    private fun findProductInJson(element: JsonElement): JsonLdProduct? {
        if (element.isJsonArray) {
            for (item in element.asJsonArray) {
                findProductInJson(item)?.let { return it }
            }
            return null
        }
        if (!element.isJsonObject) return null
        val obj = element.asJsonObject
        val typeStr = obj.get("@type")?.toString()?.lowercase().orEmpty()
        if (typeStr.contains("product")) {
            val title = obj.get("name")?.takeIf { it.isJsonPrimitive }?.asString
            val imageEl = obj.get("image")
            val imageUrl = when {
                imageEl == null -> null
                imageEl.isJsonPrimitive -> imageEl.asString
                imageEl.isJsonArray && imageEl.asJsonArray.size() > 0 -> imageEl.asJsonArray[0].asString
                imageEl.isJsonObject -> imageEl.asJsonObject.get("url")?.asString
                else -> null
            }
            val offers = obj.get("offers")
            var price: String? = null
            var currency: String? = null
            if (offers != null) {
                val offerObj = when {
                    offers.isJsonObject -> offers.asJsonObject
                    offers.isJsonArray && offers.asJsonArray.size() > 0 && offers.asJsonArray[0].isJsonObject ->
                        offers.asJsonArray[0].asJsonObject
                    else -> null
                }
                if (offerObj != null) {
                    price = offerObj.get("price")?.takeIf { it.isJsonPrimitive }?.asString
                        ?: offerObj.get("lowPrice")?.takeIf { it.isJsonPrimitive }?.asString
                    currency = offerObj.get("priceCurrency")?.takeIf { it.isJsonPrimitive }?.asString
                }
            }
            return JsonLdProduct(title = title, imageUrl = imageUrl, price = price, currency = currency)
        }
        if (obj.has("@graph")) {
            findProductInJson(obj.get("@graph"))?.let { return it }
        }
        return null
    }

    private fun extractFallbackHtmlPrice(html: String): String? {
        val patterns = listOf(
            Regex("\"priceAmount\"\\s*:\\s*\"?([0-9]+(?:\\.[0-9]{1,2})?)\"?"),
            Regex("\"finalPrice\"\\s*:\\s*\"?([0-9]+(?:\\.[0-9]{1,2})?)\"?"),
            Regex("\"sellingPrice\"\\s*:\\s*\"?([0-9]+(?:\\.[0-9]{1,2})?)\"?"),
            Regex("₹\\s*([0-9]{1,3}(?:,[0-9]{2,3})*(?:\\.[0-9]{1,2})?)"),
            Regex("\\$\\s*([0-9]{1,3}(?:,[0-9]{3})*(?:\\.[0-9]{1,2})?)")
        )
        for (p in patterns) {
            val found = p.find(html)?.groupValues?.getOrNull(1)
            if (!found.isNullOrBlank()) return found
        }
        return null
    }

    private fun detectCurrencyFromHtml(html: String): String {
        return when {
            html.contains("₹") || html.contains("\"INR\"") -> "INR"
            html.contains("€") || html.contains("\"EUR\"") -> "EUR"
            html.contains("£") || html.contains("\"GBP\"") -> "GBP"
            html.contains("$") || html.contains("\"USD\"") -> "USD"
            else -> "INR"
        }
    }

    private fun sanitizePrice(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val cleaned = raw.replace(",", "").replace(Regex("[^0-9.]"), "").trim()
        val parsed = cleaned.toDoubleOrNull() ?: return null
        if (parsed <= 0.0) return null
        return if (parsed % 1.0 == 0.0) parsed.toLong().toString() else String.format(java.util.Locale.US, "%.2f", parsed)
    }

    private fun normalizeCurrency(raw: String?): String {
        val v = raw?.trim()?.uppercase().orEmpty()
        return when (v) {
            "₹", "RS", "INR" -> "INR"
            "$", "USD" -> "USD"
            "€", "EUR" -> "EUR"
            "£", "GBP" -> "GBP"
            "" -> "INR"
            else -> v
        }
    }

    private fun decodeHtmlEntities(input: String): String {
        return input
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&nbsp;", " ")
    }

    private fun cleanText(input: String): String {
        return input.replace(Regex("\\s+"), " ").trim().take(160)
    }
}

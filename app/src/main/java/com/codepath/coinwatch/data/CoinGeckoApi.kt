package com.codepath.coinwatch.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/** The free API allows only a few calls per minute. */
class RateLimitedException : IOException("CoinGecko rate limit reached")

/**
 * Small wrapper around the free CoinGecko API (no key required).
 * Every function is a suspend function that does its network work on the IO dispatcher.
 */
object CoinGeckoApi {

    private const val BASE = "https://api.coingecko.com/api/v3"

    private val client = OkHttpClient.Builder()
        .callTimeout(20, TimeUnit.SECONDS)
        .build()

    /** GET /coins/markets: top coins by market cap, or only the given ids. */
    suspend fun markets(ids: Collection<String>? = null, perPage: Int = 100): List<Coin> =
        withContext(Dispatchers.IO) {
            val url = "$BASE/coins/markets".toHttpUrl().newBuilder()
                .addQueryParameter("vs_currency", "usd")
                .addQueryParameter("order", "market_cap_desc")
                .addQueryParameter("per_page", perPage.toString())
                .addQueryParameter("page", "1")
                .addQueryParameter("sparkline", "false")
                .addQueryParameter("price_change_percentage", "24h")
                .apply { if (!ids.isNullOrEmpty()) addQueryParameter("ids", ids.joinToString(",")) }
                .build()
            val array = JSONArray(get(url))
            List(array.length()) { i -> parseMarketCoin(array.getJSONObject(i)) }
        }

    /** GET /search: returns matching coin ids, best match first. */
    suspend fun search(query: String, limit: Int = 20): List<String> =
        withContext(Dispatchers.IO) {
            val url = "$BASE/search".toHttpUrl().newBuilder()
                .addQueryParameter("query", query)
                .build()
            val coins = JSONObject(get(url)).optJSONArray("coins") ?: JSONArray()
            List(minOf(coins.length(), limit)) { i -> coins.getJSONObject(i).getString("id") }
        }

    /** GET /coins/{id}: stats + description for the detail screen. */
    suspend fun details(id: String): CoinDetails =
        withContext(Dispatchers.IO) {
            val url = "$BASE/coins/$id".toHttpUrl().newBuilder()
                .addQueryParameter("localization", "false")
                .addQueryParameter("tickers", "false")
                .addQueryParameter("community_data", "false")
                .addQueryParameter("developer_data", "false")
                .addQueryParameter("sparkline", "false")
                .build()
            val json = JSONObject(get(url))
            val market = json.optJSONObject("market_data")
            val coin = Coin(
                id = json.getString("id"),
                symbol = json.optString("symbol"),
                name = json.optString("name"),
                imageUrl = json.optJSONObject("image")?.optString("large"),
                price = market?.optJSONObject("current_price").usd(),
                change24h = market?.nullableDouble("price_change_percentage_24h"),
                marketCap = market?.optJSONObject("market_cap").usd(),
                volume24h = market?.optJSONObject("total_volume").usd(),
                rank = json.nullableInt("market_cap_rank"),
            )
            val description = json.optJSONObject("description")?.optString("en").orEmpty()
            CoinDetails(coin, description)
        }

    /** GET /coins/{id}/market_chart: price history; days = "1", "7", "30" or "365". */
    suspend fun chart(id: String, days: String): List<PricePoint> =
        withContext(Dispatchers.IO) {
            val url = "$BASE/coins/$id/market_chart".toHttpUrl().newBuilder()
                .addQueryParameter("vs_currency", "usd")
                .addQueryParameter("days", days)
                .build()
            val prices = JSONObject(get(url)).optJSONArray("prices") ?: JSONArray()
            List(prices.length()) { i ->
                val pair = prices.getJSONArray(i)
                PricePoint(pair.getLong(0), pair.getDouble(1))
            }
        }

    // ---- helpers ----

    private fun get(url: HttpUrl): String {
        val request = Request.Builder().url(url).header("Accept", "application/json").build()
        client.newCall(request).execute().use { response ->
            if (response.code == 429) throw RateLimitedException()
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            return response.body?.string() ?: throw IOException("Empty response")
        }
    }

    private fun parseMarketCoin(o: JSONObject) = Coin(
        id = o.getString("id"),
        symbol = o.optString("symbol"),
        name = o.optString("name"),
        imageUrl = o.optString("image").ifEmpty { null },
        price = o.nullableDouble("current_price"),
        change24h = o.nullableDouble("price_change_percentage_24h"),
        marketCap = o.nullableDouble("market_cap"),
        volume24h = o.nullableDouble("total_volume"),
        rank = o.nullableInt("market_cap_rank"),
    )

    private fun JSONObject.nullableDouble(key: String): Double? =
        if (!has(key) || isNull(key)) null else optDouble(key).takeUnless { it.isNaN() }

    private fun JSONObject.nullableInt(key: String): Int? =
        if (!has(key) || isNull(key)) null else optInt(key)

    private fun JSONObject?.usd(): Double? = this?.nullableDouble("usd")
}

package com.codepath.coinwatch.data

/** One row in the coin list (from CoinGecko /coins/markets). */
data class Coin(
    val id: String,
    val symbol: String,
    val name: String,
    val imageUrl: String?,
    val price: Double?,
    val change24h: Double?,
    val marketCap: Double?,
    val volume24h: Double?,
    val rank: Int?,
)

/** Extra info for the detail screen (from CoinGecko /coins/{id}). */
data class CoinDetails(
    val coin: Coin,
    val descriptionHtml: String,
)

/** One point on the price chart: time in ms + USD price. */
data class PricePoint(val time: Long, val price: Double)

package com.codepath.coinwatch.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.method.LinkMovementMethod
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.text.HtmlCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.codepath.coinwatch.R
import com.codepath.coinwatch.data.Coin
import com.codepath.coinwatch.data.CoinGeckoApi
import com.codepath.coinwatch.data.FavoritesStore
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Coin detail: price, chart with 24h/7d/30d/1y ranges, stats, description, favorite button. */
class DetailActivity : AppCompatActivity() {

    private lateinit var coinId: String
    private lateinit var favorites: FavoritesStore

    private lateinit var priceText: TextView
    private lateinit var changeText: TextView
    private lateinit var favoriteButton: MaterialButton
    private lateinit var chart: PriceChartView
    private lateinit var chartProgress: ProgressBar
    private lateinit var marketCapText: TextView
    private lateinit var volumeText: TextView
    private lateinit var rankText: TextView
    private lateinit var aboutText: TextView
    private lateinit var icon: ImageView

    private var chartJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        coinId = intent.getStringExtra(EXTRA_ID) ?: return finish()
        favorites = FavoritesStore(this)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.title = getString(
            R.string.detail_title,
            intent.getStringExtra(EXTRA_NAME).orEmpty(),
            intent.getStringExtra(EXTRA_SYMBOL).orEmpty().uppercase(),
        )
        toolbar.setNavigationOnClickListener { finish() }

        icon = findViewById(R.id.detailIcon)
        priceText = findViewById(R.id.detailPrice)
        changeText = findViewById(R.id.detailChange)
        favoriteButton = findViewById(R.id.favoriteButton)
        chart = findViewById(R.id.priceChart)
        chartProgress = findViewById(R.id.chartProgress)
        marketCapText = findViewById(R.id.statMarketCap)
        volumeText = findViewById(R.id.statVolume)
        rankText = findViewById(R.id.statRank)
        aboutText = findViewById(R.id.aboutText)
        aboutText.movementMethod = LinkMovementMethod.getInstance()

        // show what we already know from the list right away
        intent.getStringExtra(EXTRA_IMAGE)?.let { Glide.with(this).load(it).circleCrop().into(icon) }
        if (intent.hasExtra(EXTRA_PRICE)) showPrice(intent.getDoubleExtra(EXTRA_PRICE, 0.0), null)

        updateFavoriteButton()
        favoriteButton.setOnClickListener {
            val pinned = favorites.toggle(coinId)
            updateFavoriteButton()
            val name = intent.getStringExtra(EXTRA_NAME).orEmpty()
            Toast.makeText(this, getString(if (pinned) R.string.pinned else R.string.unpinned, name), Toast.LENGTH_SHORT).show()
        }

        findViewById<ChipGroup>(R.id.rangeGroup).setOnCheckedStateChangeListener { _, checkedIds ->
            when (checkedIds.firstOrNull()) {
                R.id.range24h -> loadChart("1")
                R.id.range7d -> loadChart("7")
                R.id.range30d -> loadChart("30")
                R.id.range1y -> loadChart("365")
            }
        }

        loadDetails()
        loadChart("7")
    }

    private fun loadDetails() {
        lifecycleScope.launch {
            runCatching { CoinGeckoApi.details(coinId) }
                .onSuccess { details ->
                    val coin = details.coin
                    showPrice(coin.price, coin.change24h)
                    marketCapText.text = Format.compact(coin.marketCap)
                    volumeText.text = Format.compact(coin.volume24h)
                    rankText.text = coin.rank?.let { "#$it" } ?: "—"
                    aboutText.text = if (details.descriptionHtml.isBlank()) getString(R.string.no_description)
                    else HtmlCompat.fromHtml(details.descriptionHtml, HtmlCompat.FROM_HTML_MODE_COMPACT)
                    if (intent.getStringExtra(EXTRA_IMAGE) == null) {
                        Glide.with(this@DetailActivity).load(coin.imageUrl).circleCrop().into(icon)
                    }
                }
                .onFailure { e ->
                    if (e is CancellationException) throw e
                    aboutText.text = e.toMessage(this@DetailActivity)
                }
        }
    }

    private fun loadChart(days: String) {
        chartJob?.cancel()
        chartJob = lifecycleScope.launch {
            chartProgress.isVisible = true
            runCatching { CoinGeckoApi.chart(coinId, days) }
                .onSuccess { points -> chart.setPrices(points.map { it.price }) }
                .onFailure { e ->
                    if (e is CancellationException) throw e
                    Toast.makeText(this@DetailActivity, e.toMessage(this@DetailActivity), Toast.LENGTH_SHORT).show()
                }
            chartProgress.isVisible = false
        }
    }

    private fun showPrice(price: Double?, change: Double?) {
        priceText.text = Format.price(price)
        changeText.isVisible = change != null
        changeText.text = Format.percent(change)
        changeText.setTextColor(ContextCompat.getColor(this, CoinAdapter.changeColor(change)))
    }

    private fun updateFavoriteButton() {
        val pinned = favorites.isFavorite(coinId)
        favoriteButton.setText(if (pinned) R.string.favorited else R.string.favorite)
        favoriteButton.setIconResource(if (pinned) R.drawable.ic_star else R.drawable.ic_star_outline)
    }

    companion object {
        private const val EXTRA_ID = "id"
        private const val EXTRA_NAME = "name"
        private const val EXTRA_SYMBOL = "symbol"
        private const val EXTRA_IMAGE = "image"
        private const val EXTRA_PRICE = "price"

        fun intent(context: Context, coin: Coin) = Intent(context, DetailActivity::class.java).apply {
            putExtra(EXTRA_ID, coin.id)
            putExtra(EXTRA_NAME, coin.name)
            putExtra(EXTRA_SYMBOL, coin.symbol)
            putExtra(EXTRA_IMAGE, coin.imageUrl)
            coin.price?.let { putExtra(EXTRA_PRICE, it) }
        }
    }
}

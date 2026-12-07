package com.codepath.coinwatch.ui

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.codepath.coinwatch.R
import com.codepath.coinwatch.data.Coin
import com.codepath.coinwatch.data.CoinGeckoApi
import com.codepath.coinwatch.data.FavoritesStore
import kotlinx.coroutines.launch

/**
 * Home tab (top 100 coins + search bar) and Favorites tab (pinned coins only).
 * Pull to refresh, tap for details, long-press to pin/unpin.
 */
class CoinListFragment : Fragment(R.layout.fragment_coin_list) {

    private val favoritesOnly by lazy { requireArguments().getBoolean(ARG_FAVORITES_ONLY) }
    private lateinit var favorites: FavoritesStore
    private lateinit var adapter: CoinAdapter
    private lateinit var swipe: SwipeRefreshLayout
    private lateinit var message: TextView
    private lateinit var searchBox: EditText

    private var coins: List<Coin> = emptyList()
    private var loadedFavoriteIds: Set<String>? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        favorites = FavoritesStore(requireContext())
        swipe = view.findViewById(R.id.swipeRefresh)
        message = view.findViewById(R.id.emptyMessage)
        searchBox = view.findViewById(R.id.searchBox)

        adapter = CoinAdapter(
            isFavorite = favorites::isFavorite,
            onClick = { coin -> startActivity(DetailActivity.intent(requireContext(), coin)) },
            onLongClick = ::togglePin,
        )
        view.findViewById<RecyclerView>(R.id.coinList).apply {
            layoutManager = LinearLayoutManager(context)
            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
            adapter = this@CoinListFragment.adapter
        }

        searchBox.isVisible = !favoritesOnly
        searchBox.doAfterTextChanged { render() }
        swipe.setColorSchemeResources(R.color.brand_gold)
        swipe.setProgressBackgroundColorSchemeResource(R.color.surface)
        swipe.setOnRefreshListener { load() }

        load()
    }

    /** Called when the tab is shown again: pins may have changed on another screen. */
    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden) refreshAfterFavoritesChanged()
    }

    override fun onResume() {
        super.onResume()
        if (!isHidden) refreshAfterFavoritesChanged()
    }

    private fun refreshAfterFavoritesChanged() {
        if (!::adapter.isInitialized) return
        if (favoritesOnly && loadedFavoriteIds != null && loadedFavoriteIds != favorites.all()) load()
        else render()
    }

    private fun load() {
        val ids = favorites.all()
        if (favoritesOnly && ids.isEmpty()) {
            loadedFavoriteIds = ids
            coins = emptyList()
            swipe.isRefreshing = false
            render()
            return
        }
        swipe.isRefreshing = true
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                if (favoritesOnly) CoinGeckoApi.markets(ids = ids) else CoinGeckoApi.markets()
            }.onSuccess {
                coins = it
                loadedFavoriteIds = ids
                render()
            }.onFailure { e ->
                if (e is kotlinx.coroutines.CancellationException) throw e
                if (coins.isEmpty()) showMessage(e.toMessage(requireContext()))
                else Toast.makeText(requireContext(), e.toMessage(requireContext()), Toast.LENGTH_SHORT).show()
            }
            swipe.isRefreshing = false
        }
    }

    /** Applies the search filter and puts pinned coins first, then shows the list. */
    private fun render() {
        val query = searchBox.text.toString().trim()
        val pinned = favorites.all()
        val visible = coins
            .filter { !favoritesOnly || it.id in pinned }
            .filter {
                query.isEmpty() || it.name.contains(query, ignoreCase = true) ||
                    it.symbol.contains(query, ignoreCase = true)
            }
            .sortedByDescending { it.id in pinned } // stable sort keeps market-cap order inside each group

        // re-bind every row so the star icons stay in sync
        adapter.submitList(null)
        adapter.submitList(visible)

        when {
            visible.isNotEmpty() -> message.isVisible = false
            favoritesOnly && pinned.isEmpty() -> showMessage(getString(R.string.favorites_empty))
            coins.isNotEmpty() -> showMessage(getString(R.string.no_matches))
        }
    }

    private fun showMessage(text: String) {
        message.text = text
        message.isVisible = true
    }

    private fun togglePin(coin: Coin) {
        val pinned = favorites.toggle(coin.id)
        val msg = getString(if (pinned) R.string.pinned else R.string.unpinned, coin.name)
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
        if (favoritesOnly) loadedFavoriteIds = favorites.all()
        render()
    }

    companion object {
        private const val ARG_FAVORITES_ONLY = "favorites_only"

        fun newInstance(favoritesOnly: Boolean) = CoinListFragment().apply {
            arguments = bundleOf(ARG_FAVORITES_ONLY to favoritesOnly)
        }
    }
}

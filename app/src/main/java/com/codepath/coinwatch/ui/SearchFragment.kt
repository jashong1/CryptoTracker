package com.codepath.coinwatch.ui

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.codepath.coinwatch.R
import com.codepath.coinwatch.data.CoinGeckoApi
import com.codepath.coinwatch.data.FavoritesStore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Search tab: searches ALL coins on CoinGecko (not just the top 100) as the user types. */
class SearchFragment : Fragment(R.layout.fragment_search) {

    private lateinit var favorites: FavoritesStore
    private lateinit var adapter: CoinAdapter
    private lateinit var progress: ProgressBar
    private lateinit var message: TextView
    private var searchJob: Job? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        favorites = FavoritesStore(requireContext())
        progress = view.findViewById(R.id.searchProgress)
        message = view.findViewById(R.id.searchMessage)

        adapter = CoinAdapter(
            isFavorite = favorites::isFavorite,
            onClick = { coin -> startActivity(DetailActivity.intent(requireContext(), coin)) },
            onLongClick = { coin ->
                val pinned = favorites.toggle(coin.id)
                val msg = getString(if (pinned) R.string.pinned else R.string.unpinned, coin.name)
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                adapter.notifyItemChanged(adapter.currentList.indexOf(coin))
            },
        )
        view.findViewById<RecyclerView>(R.id.searchResults).apply {
            layoutManager = LinearLayoutManager(context)
            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
            adapter = this@SearchFragment.adapter
        }

        view.findViewById<EditText>(R.id.searchInput).doAfterTextChanged { text ->
            search(text?.toString()?.trim().orEmpty())
        }
        message.setText(R.string.search_hint_message)
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden && ::adapter.isInitialized) adapter.notifyDataSetChanged() // refresh stars
    }

    private fun search(query: String) {
        searchJob?.cancel()
        if (query.length < 2) {
            adapter.submitList(emptyList())
            progress.isVisible = false
            message.setText(R.string.search_hint_message)
            message.isVisible = true
            return
        }
        searchJob = viewLifecycleOwner.lifecycleScope.launch {
            delay(400) // wait until the user stops typing so we don't burn the rate limit
            progress.isVisible = true
            message.isVisible = false
            runCatching {
                val ids = CoinGeckoApi.search(query)
                if (ids.isEmpty()) emptyList()
                else CoinGeckoApi.markets(ids = ids).sortedBy { ids.indexOf(it.id) } // keep relevance order
            }.onSuccess { results ->
                adapter.submitList(results)
                if (results.isEmpty()) {
                    message.text = getString(R.string.search_no_results, query)
                    message.isVisible = true
                }
            }.onFailure { e ->
                if (e is kotlinx.coroutines.CancellationException) throw e
                message.text = e.toMessage(requireContext())
                message.isVisible = true
            }
            progress.isVisible = false
        }
    }
}

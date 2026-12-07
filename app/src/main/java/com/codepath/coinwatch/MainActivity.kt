package com.codepath.coinwatch

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import com.codepath.coinwatch.ui.CoinListFragment
import com.codepath.coinwatch.ui.SearchFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

/** Hosts the three tabs from the wireframe: Home, Favorites, Search. */
class MainActivity : AppCompatActivity() {

    private val tabs = linkedMapOf(
        R.id.nav_home to "home",
        R.id.nav_favorites to "favorites",
        R.id.nav_search to "search",
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val nav = findViewById<BottomNavigationView>(R.id.bottomNav)

        if (savedInstanceState == null) {
            // create all tabs once and show/hide them, so each keeps its scroll position and data
            supportFragmentManager.commit {
                add(R.id.fragmentContainer, CoinListFragment.newInstance(favoritesOnly = false), "home")
                add(R.id.fragmentContainer, CoinListFragment.newInstance(favoritesOnly = true), "favorites")
                add(R.id.fragmentContainer, SearchFragment(), "search")
            }
            supportFragmentManager.executePendingTransactions()
            showTab(R.id.nav_home)
        }

        nav.setOnItemSelectedListener { item ->
            showTab(item.itemId)
            true
        }
    }

    private fun showTab(itemId: Int) {
        val selected = tabs[itemId] ?: return
        supportFragmentManager.commit {
            tabs.values.forEach { tag ->
                val fragment: Fragment = supportFragmentManager.findFragmentByTag(tag) ?: return@forEach
                if (tag == selected) show(fragment) else hide(fragment)
            }
        }
    }
}

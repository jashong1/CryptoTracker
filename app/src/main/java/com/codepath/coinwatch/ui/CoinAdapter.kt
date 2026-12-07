package com.codepath.coinwatch.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.codepath.coinwatch.R
import com.codepath.coinwatch.data.Coin

/** Shared by the Home, Favorites and Search screens. */
class CoinAdapter(
    private val isFavorite: (String) -> Boolean,
    private val onClick: (Coin) -> Unit,
    private val onLongClick: (Coin) -> Unit,
) : ListAdapter<Coin, CoinAdapter.CoinViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CoinViewHolder =
        CoinViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_coin, parent, false))

    override fun onBindViewHolder(holder: CoinViewHolder, position: Int) = holder.bind(getItem(position))

    inner class CoinViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val icon: ImageView = view.findViewById(R.id.coinIcon)
        private val name: TextView = view.findViewById(R.id.coinName)
        private val symbol: TextView = view.findViewById(R.id.coinSymbol)
        private val price: TextView = view.findViewById(R.id.coinPrice)
        private val change: TextView = view.findViewById(R.id.coinChange)
        private val star: ImageView = view.findViewById(R.id.favoriteStar)

        fun bind(coin: Coin) {
            name.text = coin.name
            symbol.text = coin.symbol.uppercase()
            price.text = Format.price(coin.price)
            change.text = Format.percent(coin.change24h)
            change.setTextColor(ContextCompat.getColor(itemView.context, changeColor(coin.change24h)))
            star.visibility = if (isFavorite(coin.id)) View.VISIBLE else View.GONE

            Glide.with(icon).load(coin.imageUrl).circleCrop()
                .placeholder(R.drawable.coin_placeholder).into(icon)

            itemView.setOnClickListener { onClick(coin) }
            itemView.setOnLongClickListener { onLongClick(coin); true }
        }
    }

    companion object {
        fun changeColor(change: Double?) = when {
            change == null -> R.color.text_secondary
            change >= 0 -> R.color.gain_green
            else -> R.color.loss_red
        }

        private val DIFF = object : DiffUtil.ItemCallback<Coin>() {
            override fun areItemsTheSame(a: Coin, b: Coin) = a.id == b.id
            override fun areContentsTheSame(a: Coin, b: Coin) = a == b
        }
    }
}

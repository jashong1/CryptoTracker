package com.codepath.coinwatch.ui

import android.content.Context
import com.codepath.coinwatch.R
import com.codepath.coinwatch.data.RateLimitedException

fun Throwable.toMessage(context: Context): String = context.getString(
    if (this is RateLimitedException) R.string.error_rate_limited else R.string.error_network
)

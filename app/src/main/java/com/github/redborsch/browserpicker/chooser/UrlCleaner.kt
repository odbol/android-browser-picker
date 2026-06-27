package com.github.redborsch.browserpicker.chooser

import android.net.Uri

object UrlCleaner {

    private val TRACKING_PARAMS = setOf(
        // Share IDs
        "sid", "shid", "igshid",
        // Facebook
        "fbclid", "fbcid",
        // Google Analytics / UTM
        "utm_campaign", "utm_source", "utm_medium", "utm_term", "utm_content", "utm_id",
        // Google Ads
        "gclid", "gclsrc", "dclid",
        // Mailchimp
        "mc_cid", "mc_eid",
        // HubSpot
        "_hsenc", "_hsmi",
        // Microsoft
        "msclkid",
        // Marketo
        "mkt_tok",
    )

    // Maps hostname -> query param name containing the real destination URL
    private val REDIRECT_HOSTS = mapOf(
        "l.instagram.com" to "u",
        "out.reddit.com" to "url",
        "l.facebook.com" to "u",
        "lm.facebook.com" to "u",
        "www.google.com" to "url",      // google.com/url?url=...
        "click.e.groupon.com" to "url",
        "t.co" to "url",                // Twitter/X short links sometimes expose url param
    )

    fun wouldClean(uri: Uri): Boolean = clean(uri) != uri

    fun clean(uri: Uri): Uri {
        val resolved = resolveRedirect(uri)
        // Second pass: strip tracking from the resolved URL too
        return stripTrackingParams(resolved)
    }

    private fun resolveRedirect(uri: Uri): Uri {
        val host = uri.host ?: return uri
        val paramName = REDIRECT_HOSTS[host] ?: return uri
        val innerUrl = uri.getQueryParameter(paramName) ?: return uri
        return runCatching { Uri.parse(innerUrl) }.getOrDefault(uri)
    }

    private fun stripTrackingParams(uri: Uri): Uri {
        val queryParamNames = runCatching { uri.queryParameterNames }.getOrNull() ?: return uri
        val hasTracking = queryParamNames.any { it in TRACKING_PARAMS }
        if (!hasTracking) return uri

        var builder = uri.buildUpon().clearQuery()
        for (param in queryParamNames) {
            if (param !in TRACKING_PARAMS) {
                val values = uri.getQueryParameters(param)
                for (value in values) {
                    builder = builder.appendQueryParameter(param, value)
                }
            }
        }
        return builder.build()
    }
}

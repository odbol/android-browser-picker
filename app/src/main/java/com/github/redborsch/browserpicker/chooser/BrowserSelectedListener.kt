package com.github.redborsch.browserpicker.chooser

import androidx.fragment.app.Fragment
import com.github.redborsch.browserpicker.common.Settings
import com.github.redborsch.browserpicker.data.BrowserDataHandler
import com.github.redborsch.browserpicker.data.InstalledBrowserHandler
import com.github.redborsch.browserpicker.shared.model.BrowserData
import com.github.redborsch.browserpicker.shared.repository.UrlMatcher
import com.github.redborsch.browserpicker.shared.ui.OnBrowserSelectedListener

class BrowserSelectedListener(
    private val handlers: List<BrowserDataHandler>,
    private val intentFactory: BrowserIntentFactory,
    private val fragment: Fragment,
    private val shouldSaveMatcher: (() -> Boolean)? = null,
    private val matcherRegex: String? = null,
    private val shouldStripTracking: (() -> Boolean)? = null,
) : OnBrowserSelectedListener {

    override fun onBrowserSelected(browserData: BrowserData) {
        val handler = handlers.firstOrNull { it.handles(browserData) } ?: return
        val stripTracking = shouldStripTracking?.invoke() == true
        val factory = if (stripTracking) {
            intentFactory.withUri(UrlCleaner.clean(intentFactory.uri))
        } else {
            intentFactory
        }
        handler.handle(browserData, factory, fragment)
        if (handler is InstalledBrowserHandler && shouldSaveMatcher?.invoke() == true && matcherRegex != null) {
            val context = fragment.context ?: return
            Settings.getInstance(context).addUrlMatcher(
                UrlMatcher(matcherRegex, browserData.packageName, stripTracking = stripTracking)
            )
        }
    }
}

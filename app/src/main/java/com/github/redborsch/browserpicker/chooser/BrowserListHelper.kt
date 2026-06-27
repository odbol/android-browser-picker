package com.github.redborsch.browserpicker.chooser

import android.widget.CheckBox
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.LifecycleOwner
import androidx.recyclerview.widget.RecyclerView
import com.github.redborsch.browserpicker.R
import com.github.redborsch.browserpicker.common.Settings
import com.github.redborsch.browserpicker.shared.ui.BrowserListAdapter
import com.github.redborsch.lifecycle.launchOnEachStart
import com.github.redborsch.recyclerview.setVerticalLinearLayoutManager

class BrowserListHelper(
    private val viewModel: BrowserChooserViewModel,
    fragment: Fragment,
    lifecycleOwner: LifecycleOwner,
    browserList: RecyclerView,
    private val linkView: TextView,
    private val alwaysUseCheckbox: CheckBox? = null,
    private val stripTrackingCheckbox: CheckBox? = null,
) {

    private val adapter = BrowserListAdapter(lifecycleOwner)

    init {
        applySettings(viewModel.settings)

        browserList.setVerticalLinearLayoutManager()
        browserList.adapter = adapter

        with(lifecycleOwner) {
            updateIntentFactory(fragment)
            updateBrowserList(adapter)
        }
    }

    private fun LifecycleOwner.updateIntentFactory(fragment: Fragment) {
        launchOnEachStart {
            viewModel.browserIntentFactory.collect { intentFactory ->
                linkView.text = intentFactory.uri.toString()
                val host = intentFactory.uri.host
                if (alwaysUseCheckbox != null && host != null) {
                    alwaysUseCheckbox.text = fragment.getString(R.string.always_use_for_domain, host)
                    alwaysUseCheckbox.visibility = android.view.View.VISIBLE
                    if (stripTrackingCheckbox != null) {
                        stripTrackingCheckbox.visibility = android.view.View.VISIBLE
                        stripTrackingCheckbox.isEnabled = UrlCleaner.wouldClean(intentFactory.uri)
                    }
                } else {
                    alwaysUseCheckbox?.visibility = android.view.View.GONE
                    stripTrackingCheckbox?.visibility = android.view.View.GONE
                }
                adapter.onBrowserSelectedListener = createAdapterListener(fragment, intentFactory)
            }
        }
    }

    private fun applySettings(settings: Settings) {
        if (settings.truncateLink) {
            linkView.maxLines = settings.maxLinkLines
        }
    }

    private fun createAdapterListener(
        fragment: Fragment,
        intentFactory: BrowserIntentFactory,
    ) = BrowserSelectedListener(
        viewModel.handlers,
        intentFactory,
        fragment,
        shouldSaveMatcher = { alwaysUseCheckbox?.isChecked == true },
        matcherRegex = intentFactory.uri.host?.let { ".*${Regex.escape(it)}.*" },
        shouldStripTracking = { stripTrackingCheckbox?.isChecked == true },
    )

    private fun LifecycleOwner.updateBrowserList(
        adapter: BrowserListAdapter,
    ) = launchOnEachStart {
        viewModel.uriActions.collect {
            adapter.browserList = it
        }
    }
}
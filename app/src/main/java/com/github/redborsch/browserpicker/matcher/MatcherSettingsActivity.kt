package com.github.redborsch.browserpicker.matcher

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.github.redborsch.binding.setContentView
import com.github.redborsch.browserpicker.databinding.ActivityMatcherSettingsBinding
import com.github.redborsch.insets.InsetLocation
import com.github.redborsch.insets.applyDefaults
import com.github.redborsch.insets.applyInsetsAsMargins
import com.github.redborsch.insets.applyInsetsAsPaddings
import com.github.redborsch.insets.enableEdgeToEdge
import com.github.redborsch.recyclerview.setVerticalLinearLayoutManager
import com.google.android.material.color.DynamicColors
import kotlinx.coroutines.launch

class MatcherSettingsActivity : AppCompatActivity() {

    private val viewModel: MatcherSettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        DynamicColors.applyToActivityIfAvailable(this)

        val binding = ActivityMatcherSettingsBinding.inflate(layoutInflater)
        setContentView(binding)
        binding.setUp()
    }

    private fun ActivityMatcherSettingsBinding.setUp() {
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        toolbar.applyInsetsAsMargins(InsetLocation { LEFT + RIGHT + TOP })
        recyclerView.applyInsetsAsPaddings(InsetLocation { LEFT + RIGHT + BOTTOM })
        fabAdd.applyInsetsAsMargins(InsetLocation { LEFT + RIGHT + BOTTOM }, keepExisting = true)
        protectionLayout.applyDefaults()

        val adapter = MatcherAdapter(
            lifecycleOwner = this@MatcherSettingsActivity,
            onBrowserIconClick = { index ->
                PickBrowserBottomSheetFragment.newInstance(index)
                    .show(supportFragmentManager, "pick_browser")
            },
            onRegexChanged = { index, regex ->
                val current = viewModel.matchers.value.getOrNull(index) ?: return@MatcherAdapter
                viewModel.updateMatcher(index, current.copy(regex = regex))
            },
            onToggleEnabled = { index ->
                val current = viewModel.matchers.value.getOrNull(index) ?: return@MatcherAdapter
                viewModel.updateMatcher(index, current.copy(enabled = !current.enabled))
            },
            onToggleStripTracking = { index ->
                val current = viewModel.matchers.value.getOrNull(index) ?: return@MatcherAdapter
                viewModel.updateMatcher(index, current.copy(stripTracking = !current.stripTracking))
            },
            onDelete = { index ->
                viewModel.removeMatcher(index)
            },
        )

        recyclerView.setVerticalLinearLayoutManager()
        recyclerView.adapter = adapter

        lifecycleScope.launch {
            viewModel.matchers.collect { adapter.matchers = it }
        }
        lifecycleScope.launch {
            viewModel.browsers.collect { adapter.browsers = it }
        }

        fabAdd.setOnClickListener {
            viewModel.addMatcher()
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.saveSettings()
    }
}

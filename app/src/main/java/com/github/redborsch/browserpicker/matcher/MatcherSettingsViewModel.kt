package com.github.redborsch.browserpicker.matcher

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.github.redborsch.browserpicker.common.Settings
import com.github.redborsch.browserpicker.data.BrowserListRepositoryFactory
import com.github.redborsch.browserpicker.shared.model.BrowserData
import com.github.redborsch.browserpicker.shared.repository.UrlMatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MatcherSettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val settings = Settings.getInstance(application)
    private val repo = BrowserListRepositoryFactory(application)

    private val _matchers = MutableStateFlow<List<UrlMatcher>>(emptyList())
    val matchers: StateFlow<List<UrlMatcher>> = _matchers.asStateFlow()

    private val _browsers = MutableStateFlow<List<BrowserData>>(emptyList())
    val browsers: StateFlow<List<BrowserData>> = _browsers.asStateFlow()

    init {
        _matchers.value = settings.urlMatchers.toMutableList()
        viewModelScope.launch {
            _browsers.value = repo.createListRepositoryForCustomizing(settings.browserList)
                .queryBrowserList(Uri.parse(settings.testUrl))
                .filter { !it.isNonBrowserApplication }
        }
    }

    fun addMatcher() {
        _matchers.value = _matchers.value + UrlMatcher("", "", enabled = true)
    }

    fun updateMatcher(index: Int, matcher: UrlMatcher) {
        val list = _matchers.value.toMutableList()
        if (index in list.indices) {
            list[index] = matcher
            _matchers.value = list
        }
    }

    fun removeMatcher(index: Int) {
        val list = _matchers.value.toMutableList()
        if (index in list.indices) {
            list.removeAt(index)
            _matchers.value = list
        }
    }

    fun saveSettings() {
        settings.urlMatchers = _matchers.value.filter {
            it.packageName.isNotEmpty() && it.regex.isNotEmpty()
        }
    }
}

package com.github.redborsch.browserpicker.matcher

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.lifecycle.LifecycleOwner
import androidx.recyclerview.widget.RecyclerView
import com.github.redborsch.browserpicker.databinding.ItemMatcherEntryBinding
import com.github.redborsch.browserpicker.shared.model.BrowserData
import com.github.redborsch.browserpicker.shared.repository.UrlMatcher

class MatcherAdapter(
    private val lifecycleOwner: LifecycleOwner,
    private val onBrowserIconClick: (index: Int) -> Unit,
    private val onRegexChanged: (index: Int, regex: String) -> Unit,
    private val onToggleEnabled: (index: Int) -> Unit,
    private val onToggleStripTracking: (index: Int) -> Unit,
    private val onDelete: (index: Int) -> Unit,
) : RecyclerView.Adapter<MatcherViewHolder>() {

    var matchers: List<UrlMatcher> = emptyList()
        @SuppressLint("NotifyDataSetChanged")
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    var browsers: List<BrowserData> = emptyList()
        @SuppressLint("NotifyDataSetChanged")
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MatcherViewHolder {
        val binding = ItemMatcherEntryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MatcherViewHolder(
            binding,
            lifecycleOwner,
            onBrowserIconClick,
            onRegexChanged,
            onToggleEnabled,
            onToggleStripTracking,
            onDelete,
        )
    }

    override fun getItemCount(): Int = matchers.size

    override fun onBindViewHolder(holder: MatcherViewHolder, position: Int) {
        holder.bind(matchers[position], position, browsers)
    }
}

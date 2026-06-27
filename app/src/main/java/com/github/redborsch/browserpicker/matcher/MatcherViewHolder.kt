package com.github.redborsch.browserpicker.matcher

import android.annotation.SuppressLint
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import androidx.appcompat.content.res.AppCompatResources
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.github.redborsch.browserpicker.R
import com.github.redborsch.browserpicker.databinding.ItemMatcherEntryBinding
import com.github.redborsch.browserpicker.shared.repository.UrlMatcher
import kotlinx.coroutines.launch

class MatcherViewHolder(
    private val binding: ItemMatcherEntryBinding,
    private val lifecycleOwner: LifecycleOwner,
    private val onBrowserIconClick: (index: Int) -> Unit,
    private val onRegexChanged: (index: Int, regex: String) -> Unit,
    private val onToggleEnabled: (index: Int) -> Unit,
    private val onToggleStripTracking: (index: Int) -> Unit,
    private val onDelete: (index: Int) -> Unit,
) : RecyclerView.ViewHolder(binding.root) {

    private var adapterPosition: Int = RecyclerView.NO_ID.toInt()
    private var textWatcher: TextWatcher? = null

    init {
        binding.browserIcon.setOnClickListener {
            val pos = adapterPosition
            if (pos != RecyclerView.NO_ID.toInt()) {
                onBrowserIconClick(pos)
            }
        }
        binding.visibilityIndicator.setOnClickListener {
            val pos = adapterPosition
            if (pos != RecyclerView.NO_ID.toInt()) {
                onToggleEnabled(pos)
            }
        }
        binding.deleteButton.setOnClickListener {
            val pos = adapterPosition
            if (pos != RecyclerView.NO_ID.toInt()) {
                onDelete(pos)
            }
        }
        binding.regexEdit.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_DONE ||
                (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)
            ) {
                binding.regexEdit.clearFocus()
                true
            } else {
                false
            }
        }
    }

    @SuppressLint("SetTextI18n")
    fun bind(matcher: UrlMatcher, position: Int, browsers: List<com.github.redborsch.browserpicker.shared.model.BrowserData>) {
        adapterPosition = position

        textWatcher?.let { binding.regexEdit.removeTextChangedListener(it) }
        if (binding.regexEdit.text.toString() != matcher.regex) {
            binding.regexEdit.setText(matcher.regex)
        }
        val newWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                val pos = adapterPosition
                if (pos != RecyclerView.NO_ID.toInt()) {
                    onRegexChanged(pos, s?.toString() ?: "")
                }
            }
        }
        binding.regexEdit.addTextChangedListener(newWatcher)
        textWatcher = newWatcher

        bindVisibility(matcher.enabled)

        binding.stripTrackingCheckbox.setOnCheckedChangeListener(null)
        binding.stripTrackingCheckbox.isChecked = matcher.stripTracking
        binding.stripTrackingCheckbox.setOnCheckedChangeListener { _, _ ->
            val pos = adapterPosition
            if (pos != RecyclerView.NO_ID.toInt()) {
                onToggleStripTracking(pos)
            }
        }

        val browserData = browsers.find { it.packageName == matcher.packageName }
        if (browserData != null) {
            lifecycleOwner.lifecycleScope.launch {
                binding.browserIcon.setImageDrawable(browserData.loadIcon(binding.browserIcon.context))
            }
        } else {
            binding.browserIcon.setImageDrawable(
                AppCompatResources.getDrawable(binding.browserIcon.context, R.drawable.outline_question_mark_24)
            )
        }
    }

    private fun bindVisibility(enabled: Boolean) {
        val drawableResId = if (enabled) R.drawable.outline_visibility_24 else R.drawable.outline_visibility_off_24
        val alpha = if (enabled) 1.0f else 0.25f
        binding.visibilityIndicator.setImageDrawable(
            AppCompatResources.getDrawable(binding.visibilityIndicator.context, drawableResId)
        )
        binding.regexEdit.alpha = alpha
        binding.browserIcon.alpha = alpha
    }
}

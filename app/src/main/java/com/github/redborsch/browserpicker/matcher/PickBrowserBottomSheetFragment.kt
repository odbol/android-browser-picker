package com.github.redborsch.browserpicker.matcher

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.github.redborsch.browserpicker.shared.ui.BrowserListAdapter
import com.github.redborsch.browserpicker.shared.ui.OnBrowserSelectedListener
import com.github.redborsch.recyclerview.setVerticalLinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch

class PickBrowserBottomSheetFragment : BottomSheetDialogFragment() {

    private var matcherIndex: Int = -1
    private lateinit var adapter: BrowserListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        matcherIndex = arguments?.getInt(ARG_MATCHER_INDEX, -1) ?: -1
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val recyclerView = RecyclerView(requireContext())
        recyclerView.setVerticalLinearLayoutManager()
        adapter = BrowserListAdapter(this)
        recyclerView.adapter = adapter
        return recyclerView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val viewModel = ViewModelProvider(requireActivity())[MatcherSettingsViewModel::class.java]

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.browsers.collect { browsers ->
                adapter.browserList = browsers
            }
        }

        adapter.onBrowserSelectedListener = OnBrowserSelectedListener { browserData ->
            if (matcherIndex >= 0) {
                val current = viewModel.matchers.value.getOrNull(matcherIndex) ?: return@OnBrowserSelectedListener
                viewModel.updateMatcher(matcherIndex, current.copy(packageName = browserData.packageName))
            }
            dismiss()
        }
    }

    companion object {
        private const val ARG_MATCHER_INDEX = "matcher_index"

        fun newInstance(matcherIndex: Int) = PickBrowserBottomSheetFragment().apply {
            arguments = Bundle().apply {
                putInt(ARG_MATCHER_INDEX, matcherIndex)
            }
        }
    }
}

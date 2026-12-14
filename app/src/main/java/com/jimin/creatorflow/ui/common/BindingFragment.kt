package com.jimin.creatorflow.ui.common

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewbinding.ViewBinding
import kotlinx.coroutines.launch

abstract class BindingFragment<B : ViewBinding>(
    private val inflateBinding: (LayoutInflater, ViewGroup?, Boolean) -> B,
) : Fragment() {
    private var _binding: B? = null
    protected val binding: B get() = requireNotNull(_binding)
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflateBinding(inflater, container, false).also { _binding = it; markHeadings(it.root) }.root
    protected fun collectStarted(block: suspend () -> Unit) {
        viewLifecycleOwner.lifecycleScope.launch { viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { block() } }
    }
    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}

package com.jimin.creatorflow.ui.common

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.StringRes
import androidx.core.view.ViewCompat
import androidx.core.view.isVisible
import com.jimin.creatorflow.R
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.jimin.creatorflow.databinding.FragmentDevelopmentBinding

/** Stage 1 navigation destination. Product screens are scheduled for stage 2. */
abstract class DevelopmentFragment(
    @StringRes private val heading: Int,
    @StringRes private val description: Int,
    @StringRes private val actionLabel: Int? = null,
    private val actionId: Int? = null,
) : Fragment() {
    private var _binding: FragmentDevelopmentBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return FragmentDevelopmentBinding.inflate(inflater, container, false).also { _binding = it }.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = requireNotNull(_binding)
        binding.heading.setText(heading)
        ViewCompat.setAccessibilityHeading(binding.heading, true)
        binding.description.setText(description)
        binding.navigationAction.isVisible = actionLabel != null && actionId != null
        if (actionLabel != null && actionId != null) {
            binding.navigationAction.setText(actionLabel)
            binding.navigationAction.setIconResource(
                if (actionId == R.id.action_home_to_add) R.drawable.ic_add else R.drawable.ic_library
            )
            binding.navigationAction.setOnClickListener { findNavController().navigate(actionId) }
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}

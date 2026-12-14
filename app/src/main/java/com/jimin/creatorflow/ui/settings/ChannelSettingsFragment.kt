package com.jimin.creatorflow.ui.settings

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.jimin.creatorflow.R
import com.jimin.creatorflow.databinding.*
import com.jimin.creatorflow.ui.adapter.*
import com.jimin.creatorflow.ui.common.*
import com.jimin.creatorflow.ui.preview.*

class ChannelSettingsFragment : BindingFragment<FragmentChannelSettingsBinding>(FragmentChannelSettingsBinding::inflate) {
    private val model: PreviewViewModel by activityViewModels()
    private val header = SingleBindingAdapter(ItemSettingsHeaderBinding::inflate)
    private val channels = ChannelAdapter()
    private val footer = SingleBindingAdapter(ItemSettingsFooterBinding::inflate)
    private var dialog: AlertDialog? = null
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.settingsList.layoutManager = LinearLayoutManager(requireContext())
        binding.settingsList.adapter = sections(header, channels, footer)
        header.render { }
        footer.render { f ->
            val version = requireContext().packageManager.getPackageInfo(requireContext().packageName, 0).versionName
            f.appVersion.text = getString(R.string.app_version_format, version)
            f.resetSamples.setOnClickListener {
                if (dialog?.isShowing != true) {
                    dialog = MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.reset_title).setMessage(R.string.reset_body)
                        .setNegativeButton(R.string.cancel, null).setPositiveButton(R.string.confirm) { _, _ ->
                            model.reset()
                            Snackbar.make(binding.root, R.string.reset_done, Snackbar.LENGTH_LONG).show()
                        }.show()
                }
            }
        }
        collectStarted {
            model.items.collect { data ->
                channels.submitList(PreviewChannel.entries.map { channel ->
                    val items = data.filter { it.channel == channel }
                    ChannelSummary(channel, items.size, items.count { it.status == PreviewStatus.PUBLISHED }, items.sumOf { it.views })
                })
            }
        }
    }
    override fun onDestroyView() {
        binding.settingsList.adapter = null
        dialog?.dismiss(); dialog = null
        super.onDestroyView()
    }
}

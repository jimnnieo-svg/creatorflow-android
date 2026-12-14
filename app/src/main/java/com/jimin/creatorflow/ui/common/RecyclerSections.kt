package com.jimin.creatorflow.ui.common

import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.RecyclerView

fun sections(vararg adapters: RecyclerView.Adapter<out RecyclerView.ViewHolder>) =
    ConcatAdapter(ConcatAdapter.Config.Builder().setStableIdMode(ConcatAdapter.Config.StableIdMode.ISOLATED_STABLE_IDS).build(), *adapters)

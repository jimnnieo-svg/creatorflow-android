package com.jimin.creatorflow

import android.graphics.Color
import android.os.Bundle
import androidx.activity.viewModels
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.navigation.fragment.NavHostFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.jimin.creatorflow.ui.preview.PreviewViewModel
import com.jimin.creatorflow.ui.preview.PreviewMode
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.jimin.creatorflow.databinding.ActivityMainBinding
import com.jimin.creatorflow.ui.common.NavigationDestinations

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val preview: PreviewViewModel by viewModels()
    private var isTopLevel = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val host = supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment
        val controller = host.navController
        val appBar = AppBarConfiguration(NavigationDestinations.topLevel)
        binding.toolbar.setupWithNavController(controller, appBar)
        binding.bottomNavigation.setupWithNavController(controller)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.previewStates.setOnClickListener {
            val labels = intArrayOf(R.string.preview_mode_ready, R.string.preview_mode_empty, R.string.preview_mode_loading, R.string.preview_mode_error, R.string.preview_mode_stress)
            MaterialAlertDialogBuilder(this).setTitle(R.string.preview_dialog)
                .setItems(labels.map(::getString).toTypedArray()) { _, which ->
                    when (which) {
                        0 -> preview.setMode(PreviewMode.READY)
                        1 -> preview.setMode(PreviewMode.EMPTY)
                        2 -> preview.setMode(PreviewMode.LOADING)
                        3 -> preview.setMode(PreviewMode.ERROR)
                        4 -> preview.reset(stress = true)
                    }
                }.show()
        }
        applyInsets()
        controller.addOnDestinationChangedListener { _, destination, arguments ->
            if (destination.id == R.id.contentAddFragment && (arguments?.getLong("contentId", -1) ?: -1) > 0) {
                binding.toolbar.setTitle(R.string.edit_heading)
            }
            binding.previewStates.isVisible = destination.id == R.id.homeFragment || destination.id == R.id.contentListFragment
            isTopLevel = NavigationDestinations.isTopLevel(destination.id)
            binding.bottomNavigation.isVisible = isTopLevel
            WindowCompat.getInsetsController(window, binding.root).hide(WindowInsetsCompat.Type.ime())
            ViewCompat.requestApplyInsets(binding.root)
        }
    }

    private fun applyInsets() {
        // NavigationBarView handles its own system navigation inset. Reserve that
        // inset for the host only on secondary screens, and always reserve IME space.
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            binding.bottomNavigation.isVisible = isTopLevel && !insets.isVisible(WindowInsetsCompat.Type.ime())
            binding.root.setPadding(bars.left, bars.top, bars.right, 0)
            binding.navHost.setPadding(
                0, 0, 0,
                if (binding.bottomNavigation.isVisible)
                    (ime.bottom - bars.bottom).coerceAtLeast(0)
                else maxOf(bars.bottom, ime.bottom)
            )
            insets
        }
    }
}

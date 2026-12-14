package com.jimin.creatorflow

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.button.MaterialButton
import com.jimin.creatorflow.databinding.ActivityMainBinding
import com.jimin.creatorflow.ui.common.NavigationDestinations

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var isTopLevel = true
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT))
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val controller = (supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment).navController
        binding.toolbar.setupWithNavController(controller, AppBarConfiguration(NavigationDestinations.topLevel))
        binding.toolbar.subtitle = getString(R.string.preview_short)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.toolbar.inflateMenu(R.menu.toolbar_actions)
        val action = binding.toolbar.menu.findItem(R.id.action_toolbar_add)
        action.actionView?.findViewById<MaterialButton>(R.id.toolbar_add)?.setOnClickListener {
            controller.navigate(if (controller.currentDestination?.id == R.id.homeFragment) R.id.action_home_to_add else R.id.action_list_to_add)
        }
        binding.bottomNavigation.setupWithNavController(controller)
        applyInsets()
        controller.addOnDestinationChangedListener { _, destination, arguments ->
            if (destination.id == R.id.contentAddFragment && (arguments?.getLong("contentId", -1) ?: -1) > 0)
                binding.toolbar.setTitle(R.string.edit_heading)
            action.isVisible = destination.id == R.id.homeFragment || destination.id == R.id.contentListFragment
            isTopLevel = NavigationDestinations.isTopLevel(destination.id)
            binding.bottomNavigation.isVisible = isTopLevel
            WindowCompat.getInsetsController(window, binding.root).hide(WindowInsetsCompat.Type.ime())
            ViewCompat.requestApplyInsets(binding.root)
        }
    }
    private fun applyInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            binding.bottomNavigation.isVisible = isTopLevel && !insets.isVisible(WindowInsetsCompat.Type.ime())
            binding.root.setPadding(bars.left, bars.top, bars.right, 0)
            binding.navHost.setPadding(0, 0, 0, if (binding.bottomNavigation.isVisible) 0 else maxOf(bars.bottom, ime.bottom))
            insets
        }
    }
}

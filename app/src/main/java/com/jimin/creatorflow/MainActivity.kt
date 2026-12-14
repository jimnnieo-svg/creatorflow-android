package com.jimin.creatorflow

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.jimin.creatorflow.databinding.ActivityMainBinding
import com.jimin.creatorflow.ui.common.NavigationDestinations

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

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
        applyInsets()
        controller.addOnDestinationChangedListener { _, destination, _ ->
            binding.bottomNavigation.isVisible = NavigationDestinations.isTopLevel(destination.id)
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

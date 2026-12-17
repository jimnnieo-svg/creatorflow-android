package com.jimin.creatorflow

import android.graphics.Color
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import androidx.core.content.IntentCompat
import com.jimin.creatorflow.ocr.*
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.core.os.bundleOf
import com.google.android.material.snackbar.Snackbar
import com.jimin.creatorflow.ui.preview.WorkspaceViewModel
import kotlinx.coroutines.launch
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

internal fun incomingImageUris(intent: Intent, packageName: String): List<Uri> = runCatching {
    val streams = if (intent.action == Intent.ACTION_SEND_MULTIPLE)
        IntentCompat.getParcelableArrayListExtra(intent, Intent.EXTRA_STREAM, Uri::class.java).orEmpty()
    else listOfNotNull(IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java))
    val clip = intent.clipData
    (streams + if (clip != null) (0 until minOf(clip.itemCount, 9)).mapNotNull { clip.getItemAt(it).uri } else emptyList())
        .distinct().filter { it.scheme == "content" && it.authority != "$packageName.media" }
}.getOrDefault(emptyList())

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var isTopLevel = true
    private val model: WorkspaceViewModel by viewModels()
    private val ocr: OcrSessionViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT))
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val controller = (supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment).navController
        binding.toolbar.setupWithNavController(controller, AppBarConfiguration(NavigationDestinations.topLevel))
        binding.toolbar.subtitle = null
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.toolbar.inflateMenu(R.menu.toolbar_actions)
        val action = binding.toolbar.menu.findItem(R.id.action_toolbar_add)
        action.actionView?.findViewById<MaterialButton>(R.id.toolbar_add)?.setOnClickListener {
            controller.navigate(if (controller.currentDestination?.id == R.id.homeFragment) R.id.action_home_to_add else R.id.action_list_to_add)
        }
        binding.bottomNavigation.setupWithNavController(controller)
        applyInsets()
        if (savedInstanceState == null) binding.root.post { if (!openSharedImages(intent)) openContent(intent) }
        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) {
            model.error.collect { message -> if (message != null) { Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show(); model.error.value = null } }
        } }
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
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); setIntent(intent); if (!openSharedImages(intent)) openContent(intent) }
    private fun openSharedImages(intent: Intent?): Boolean {
        if(intent?.action !in setOf(Intent.ACTION_SEND,Intent.ACTION_SEND_MULTIPLE))return false
        if(intent?.type?.startsWith("image/")!=true) { Snackbar.make(binding.root,R.string.ocr_invalid_share,Snackbar.LENGTH_LONG).show();return true }
        val uris = incomingImageUris(intent, packageName)
        // Keep the Activity's recreation state sanitized without mutating the caller's Intent.
        setIntent(Intent(intent).apply { removeExtra(Intent.EXTRA_STREAM); clipData=null; action=Intent.ACTION_MAIN })
        if(uris.isEmpty()) { Snackbar.make(binding.root,R.string.ocr_invalid_share,Snackbar.LENGTH_LONG).show();return true }
        val controller=(supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment).navController
        if(controller.currentDestination?.id!=R.id.growthInsightsFragment)controller.navigate(R.id.growthInsightsFragment)
        showOcr();ocr.add(uris)
        return true
    }
    private fun openContent(intent: Intent?) {
        val id = intent?.getLongExtra("contentId", -1) ?: -1
        if (id > 0) {
            val controller = (supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment).navController
            if (controller.currentDestination?.id != R.id.contentDetailFragment ||
                controller.currentBackStackEntry?.arguments?.getLong("contentId") != id)
                controller.navigate(R.id.contentDetailFragment, bundleOf("contentId" to id))
            intent?.removeExtra("contentId")
        }
    }
    override fun onResume() { super.onResume(); model.resume() }
    override fun onPause() { model.pause(); super.onPause() }
    private fun applyInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNavigation) { _, insets -> insets }

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            binding.bottomNavigation.isVisible = isTopLevel && !insets.isVisible(WindowInsetsCompat.Type.ime())
            binding.root.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, ime.bottom))
            binding.navHost.setPadding(0, 0, 0, 0)
            WindowInsetsCompat.CONSUMED
        }
    }
}

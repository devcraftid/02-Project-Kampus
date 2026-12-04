package com.smartlife.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import com.smartlife.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Request Notification permission for Android 13+
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }
        
        // Make background full screen
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT

        setupNavigation()
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        // Setup bottom nav
        NavigationUI.setupWithNavController(binding.bottomNavigationView, navController)

        // Control bottom nav visibility per destination
        navController.addOnDestinationChangedListener { _, destination, _ ->
            val shouldHideBottomNav = destination.id !in setOf(
                R.id.dashboardFragment,
                R.id.activityManagerFragment,
                R.id.calendarFragment,
                R.id.financeFragment,
                R.id.moreMenuFragment
            )
            if (shouldHideBottomNav) {
                binding.bottomNavigationView.visibility = android.view.View.GONE
            } else {
                binding.bottomNavigationView.visibility = android.view.View.VISIBLE
            }
        }
        
        // NavigationUI handles selection and reselection automatically
    }
}
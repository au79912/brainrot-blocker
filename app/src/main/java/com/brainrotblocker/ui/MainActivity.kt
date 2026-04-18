package com.brainrotblocker.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import com.brainrotblocker.R
import com.brainrotblocker.databinding.ActivityMainBinding
import com.brainrotblocker.prefs.AppPreferences
import com.brainrotblocker.util.PermissionHelper

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHost.navController

        // If all permissions are already granted, jump straight to settings
        if (savedInstanceState == null && allPermissionsGranted()) {
            navController.navigate(R.id.action_onboarding_to_settings)
        }
    }

    private fun allPermissionsGranted(): Boolean =
        PermissionHelper.hasOverlayPermission(this) &&
            PermissionHelper.hasAccessibilityPermission(this)
}

package com.brainrotblocker.ui.settings

import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.brainrotblocker.R
import com.brainrotblocker.databinding.FragmentSettingsBinding
import com.brainrotblocker.util.PermissionHelper
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SettingsViewModel by viewModels()

    // Guard to prevent switch listener from firing while we set programmatic state
    private var updatingUi = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadAppIcons()
        observePrefs()
        setupSwitchListeners()
    }

    override fun onResume() {
        super.onResume()
        checkPermissions()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun observePrefs() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.masterEnabled.collectLatest { enabled ->
                updatingUi = true
                binding.switchMaster.isChecked = enabled
                updatingUi = false
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.instagramEnabled.collectLatest { enabled ->
                updatingUi = true
                binding.switchInstagram.isChecked = enabled
                updatingUi = false
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.youtubeEnabled.collectLatest { enabled ->
                updatingUi = true
                binding.switchYoutube.isChecked = enabled
                updatingUi = false
            }
        }
    }

    private fun setupSwitchListeners() {
        binding.switchMaster.setOnCheckedChangeListener { _, checked ->
            if (!updatingUi) viewModel.setMasterEnabled(checked)
        }
        binding.switchInstagram.setOnCheckedChangeListener { _, checked ->
            if (!updatingUi) viewModel.setInstagramEnabled(checked)
        }
        binding.switchYoutube.setOnCheckedChangeListener { _, checked ->
            if (!updatingUi) viewModel.setYoutubeEnabled(checked)
        }
    }

    private fun loadAppIcons() {
        val pm = requireContext().packageManager
        tryLoadIcon(pm, "com.instagram.android") { binding.imgInstagram.setImageDrawable(it) }
        tryLoadIcon(pm, "com.google.android.youtube") { binding.imgYoutube.setImageDrawable(it) }
    }

    private fun tryLoadIcon(
        pm: PackageManager,
        pkg: String,
        apply: (android.graphics.drawable.Drawable) -> Unit
    ) {
        try {
            apply(pm.getApplicationIcon(pkg))
        } catch (e: PackageManager.NameNotFoundException) {
            // App not installed; leave default icon
        }
    }

    private fun checkPermissions() {
        val ctx = context ?: return
        val allOk = PermissionHelper.hasOverlayPermission(ctx) &&
            PermissionHelper.hasAccessibilityPermission(ctx)
        binding.cardPermissionsWarning.visibility = if (allOk) View.GONE else View.VISIBLE
        binding.cardPermissionsWarning.setOnClickListener {
            findNavController().navigate(R.id.action_settings_to_onboarding)
        }
    }
}

package com.brainrotblocker.ui.onboarding

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.brainrotblocker.R
import com.brainrotblocker.databinding.FragmentOnboardingBinding
import com.brainrotblocker.databinding.ItemPermissionStepBinding
import com.brainrotblocker.util.PermissionHelper

class OnboardingFragment : Fragment() {

    private var _binding: FragmentOnboardingBinding? = null
    private val binding get() = _binding!!

    private val handler = Handler(Looper.getMainLooper())

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { updateStepStates() }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboardingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val stepNotif = ItemPermissionStepBinding.bind(binding.stepNotifications.root)
        val stepOverlay = ItemPermissionStepBinding.bind(binding.stepOverlay.root)
        val stepA11y = ItemPermissionStepBinding.bind(binding.stepAccessibility.root)

        stepNotif.stepTitle.text = getString(R.string.step_notifications_title)
        stepNotif.stepDesc.text = getString(R.string.step_notifications_desc)

        stepOverlay.stepTitle.text = getString(R.string.step_overlay_title)
        stepOverlay.stepDesc.text = getString(R.string.step_overlay_desc)

        stepA11y.stepTitle.text = getString(R.string.step_accessibility_title)
        stepA11y.stepDesc.text = getString(R.string.step_accessibility_desc)

        stepNotif.btnGrant.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        stepOverlay.btnGrant.setOnClickListener {
            PermissionHelper.requestOverlayPermission(requireActivity())
        }

        stepA11y.btnGrant.setOnClickListener {
            PermissionHelper.requestAccessibilityPermission(requireActivity())
        }

        binding.btnGetStarted.setOnClickListener {
            findNavController().navigate(R.id.action_onboarding_to_settings)
        }

        updateStepStates()
    }

    override fun onResume() {
        super.onResume()
        updateStepStates()
        // Poll for accessibility permission since there's no callback when it's granted
        scheduleAccessibilityCheck()
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacksAndMessages(null)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun scheduleAccessibilityCheck() {
        handler.postDelayed({
            if (_binding == null) return@postDelayed
            updateStepStates()
            if (!PermissionHelper.hasAccessibilityPermission(requireContext())) {
                scheduleAccessibilityCheck()
            }
        }, 500)
    }

    private fun updateStepStates() {
        val ctx = context ?: return
        val stepNotif = ItemPermissionStepBinding.bind(binding.stepNotifications.root)
        val stepOverlay = ItemPermissionStepBinding.bind(binding.stepOverlay.root)
        val stepA11y = ItemPermissionStepBinding.bind(binding.stepAccessibility.root)

        val notifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                ctx, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else true

        val overlayGranted = PermissionHelper.hasOverlayPermission(ctx)
        val a11yGranted = PermissionHelper.hasAccessibilityPermission(ctx)

        setStepGranted(stepNotif, notifGranted)
        setStepGranted(stepOverlay, overlayGranted)
        setStepGranted(stepA11y, a11yGranted)

        val allGranted = overlayGranted && a11yGranted
        binding.btnGetStarted.isEnabled = allGranted

        if (allGranted) {
            handler.removeCallbacksAndMessages(null)
        }
    }

    private fun setStepGranted(step: ItemPermissionStepBinding, granted: Boolean) {
        if (granted) {
            step.btnGrant.text = getString(R.string.granted)
            step.btnGrant.isEnabled = false
        } else {
            step.btnGrant.text = getString(R.string.grant)
            step.btnGrant.isEnabled = true
        }
    }
}

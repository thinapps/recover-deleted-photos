package top.thinapps.recoverdeletedphotos.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import androidx.navigation.fragment.findNavController
import top.thinapps.recoverdeletedphotos.MainActivity
import top.thinapps.recoverdeletedphotos.R
import top.thinapps.recoverdeletedphotos.databinding.FragmentHomeBinding

// arg key for scan destination
private const val ARG_TYPE = "type"

class HomeFragment : Fragment() {

    // viewbinding backing property
    private var _vb: FragmentHomeBinding? = null
    private val vb get() = _vb!!

    // media type choices
    private enum class TypeChoice { PHOTOS, VIDEOS, AUDIO }

    // pending type across permission request
    private var pendingType: TypeChoice? = null

    // tracks which permissions were already requested in this view session
    private val requestedPermissions = mutableSetOf<String>()

    // prevents duplicate navigation from rapid repeat taps
    private var navigating = false

    // request only the selected media type, including native partial access when available
    private val requestPerm = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        // skip if fragment or its view is no longer active
        val binding = _vb ?: return@registerForActivityResult
        if (!isAdded) return@registerForActivityResult

        // read and clear pending type
        val type = pendingType
        pendingType = null

        // navigate on success else refresh label
        if (type != null && mediaAccess(requireContext(), requiredPerm(type)) != MediaAccess.DENIED) {
            navigateToScan(type)
        } else {
            binding.startButton.isEnabled = true
            updateButtonText()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // inflate layout
        _vb = FragmentHomeBinding.inflate(inflater, container, false)
        return vb.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // ensure toolbar visible with app title
        (activity as? MainActivity)?.setToolbarVisible(true)
        (activity as? MainActivity)?.setToolbarTitle(getString(R.string.app_name))

        // show subtitle on home
        vb.subtitle.isVisible = true

        // open the in-app Recovered Photos/Videos list
        vb.buttonViewRecoveredPhotosVideos.setOnClickListener { button ->
            button.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            navigateFromHome(R.id.action_home_to_recovered)
        }

        // open the in-app Recovered Audio list
        vb.buttonViewRecoveredAudio.setOnClickListener { button ->
            button.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            navigateFromHome(R.id.action_home_to_recovered_audio)
        }

        // set initial button label
        updateButtonText()

        // keep button label in sync with radio choice
        vb.homeTypeRadioGroup.setOnCheckedChangeListener { _, _ ->
            updateButtonText()
        }

        // main action for request or scan or settings
        vb.startButton.setOnClickListener { button ->
            button.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            vb.startButton.isEnabled = false

            val type = currentType()
            val perm = requiredPerm(type)

            // flow 1 permission granted -> start scan
            if (mediaAccess(requireContext(), perm) != MediaAccess.DENIED) {
                navigateToScan(type)
                return@setOnClickListener
            }

            // flow 2 request this permission once, then route to settings after denial
            if (perm !in requestedPermissions) {
                pendingType = type
                requestedPermissions += perm
                requestPerm.launch(mediaPermissionRequest(perm))
            } else {
                openAppSettings()
                vb.startButton.isEnabled = true
            }
        }

        vb.manageAccessButton.setOnClickListener { button ->
            val perm = requiredPerm(currentType())
            if (mediaAccess(requireContext(), perm) != MediaAccess.PARTIAL) return@setOnClickListener
            button.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            pendingType = null
            requestPerm.launch(mediaPermissionRequest(perm))
        }

        // subtle entrance animation for title and subtitle
        val interp = FastOutSlowInInterpolator()

        vb.title.translationY = resources.getDimension(R.dimen.space_12)
        vb.title.alpha = 0f
        vb.title.animate()
            .translationY(0f)
            .alpha(1f)
            .setDuration(250L)
            .setInterpolator(interp)
            .start()

        vb.subtitle.alpha = 0f
        vb.subtitle.animate()
            .alpha(1f)
            .setStartDelay(60L)
            .setDuration(220L)
            .setInterpolator(interp)
            .start()
    }

    // updates the primary button text based on permission and request history
    private fun updateButtonText() {
        val perm = requiredPerm(currentType())
        val access = mediaAccess(requireContext(), perm)
        vb.limitedAccessMessage.isVisible = access == MediaAccess.PARTIAL
        vb.manageAccessButton.isVisible = access == MediaAccess.PARTIAL
        val textRes = when {
            access != MediaAccess.DENIED -> R.string.start_scan
            perm !in requestedPermissions -> R.string.start_scan
            else -> R.string.action_grant_settings
        }
        vb.startButton.text = getString(textRes)
        vb.startButton.isEnabled = true
    }

    // returns the selected media type
    private fun currentType(): TypeChoice = when {
        vb.homeTypeVideos?.isChecked == true -> TypeChoice.VIDEOS
        vb.homeTypeAudio?.isChecked == true -> TypeChoice.AUDIO
        else -> TypeChoice.PHOTOS
    }

    // returns the permission required for a given media type
    private fun requiredPerm(type: TypeChoice): String = when (type) {
        TypeChoice.PHOTOS -> Manifest.permission.READ_MEDIA_IMAGES
        TypeChoice.VIDEOS -> Manifest.permission.READ_MEDIA_VIDEO
        TypeChoice.AUDIO -> Manifest.permission.READ_MEDIA_AUDIO
    }

    // opens system app settings for this package
    private fun openAppSettings() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", requireContext().packageName, null)
        )
        startActivity(intent)
    }

    // navigates from Home only once while its destination is still active
    private fun navigateFromHome(actionId: Int, args: Bundle? = null) {
        if (navigating) return

        val nav = findNavController()
        if (nav.currentDestination?.id != R.id.homeFragment) return

        navigating = true
        try {
            nav.navigate(actionId, args)
        } catch (_: IllegalArgumentException) {
            navigating = false
            if (_vb != null) updateButtonText()
        } catch (_: IllegalStateException) {
            navigating = false
            if (_vb != null) updateButtonText()
        }
    }

    // navigates to the scan screen with the selected type
    private fun navigateToScan(type: TypeChoice) {
        navigateFromHome(
            R.id.action_home_to_scan,
            bundleOf(ARG_TYPE to type.name)
        )
    }

    override fun onResume() {
        super.onResume()
        navigating = false
        if (_vb != null) updateButtonText()
    }

    override fun onDestroyView() {
        // clear transient state and bindings
        pendingType = null
        requestedPermissions.clear()
        _vb = null
        super.onDestroyView()
    }
}

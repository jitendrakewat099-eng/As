package com.example.device

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TorchActionHandler(context: Context) : DeviceActionHandler {
    override val id: String = "torch_control"
    override val title: String = "Flashlight / Torch"
    override val description: String = "Safely toggle device camera flashlight using CameraManager"
    override val sampleCommands: List<String> = listOf(
        "Turn flashlight on",
        "Turn flashlight off",
        "टॉर्च चालू करो",
        "टॉर्च बंद करो"
    )

    private val appContext = context.applicationContext
    private val cameraManager = appContext.getSystemService(Context.CAMERA_SERVICE) as? CameraManager

    private val _isTorchOn = MutableStateFlow(false)
    val isTorchOn: StateFlow<Boolean> = _isTorchOn.asStateFlow()

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (cameraId == findFlashCameraId()) {
                _isTorchOn.value = enabled
            }
        }

        override fun onTorchModeUnavailable(cameraId: String) {
            if (cameraId == findFlashCameraId()) {
                _isTorchOn.value = false
            }
        }
    }

    init {
        try {
            cameraManager?.registerTorchCallback(torchCallback, Handler(Looper.getMainLooper()))
        } catch (_: Exception) {
            // Safe no-op on devices without camera service
        }
    }

    fun unregister() {
        try {
            cameraManager?.unregisterTorchCallback(torchCallback)
        } catch (_: Exception) {
        }
    }

    fun hasFlashHardware(): Boolean {
        return appContext.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH) &&
            findFlashCameraId() != null
    }

    private fun findFlashCameraId(): String? {
        val manager = cameraManager ?: return null
        return try {
            manager.cameraIdList.firstOrNull { id ->
                val chars = manager.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val isBack = chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
                hasFlash && isBack
            } ?: manager.cameraIdList.firstOrNull { id ->
                manager.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        } catch (_: Exception) {
            null
        }
    }

    override fun matches(command: String): Boolean {
        val lower = command.lowercase()
        val keywords = listOf(
            "flashlight", "torch", "flash light",
            "टॉर्च", "फ्लैशलाइट", "फ्लैश", "बत्ती"
        )
        return keywords.any { it in lower }
    }

    override suspend fun execute(
        command: String,
        context: Context,
        bypassConfirmation: Boolean
    ): DeviceActionResult {
        val lower = command.lowercase()
        val wantOff = listOf("off", "band", "बंद", "disable", "stop", "close").any { it in lower }
        val wantOn = listOf("on", "chalu", "चालू", "जलाओ", "enable", "start", "open").any { it in lower }
        val targetState = when {
            wantOff && !wantOn -> false
            wantOn && !wantOff -> true
            else -> !_isTorchOn.value
        }
        return setTorch(targetState)
    }

    fun setTorch(enable: Boolean): DeviceActionResult {
        if (!appContext.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)) {
            return DeviceActionResult.Unavailable(
                actionName = "Flashlight",
                reason = "This device or emulator does not have camera flash hardware."
            )
        }
        val manager = cameraManager
        val cameraId = findFlashCameraId()
        if (manager == null || cameraId == null) {
            return DeviceActionResult.Unavailable(
                actionName = "Flashlight",
                reason = "No camera unit with a flash module was detected."
            )
        }
        return try {
            manager.setTorchMode(cameraId, enable)
            _isTorchOn.value = enable
            if (enable) {
                DeviceActionResult.Executed(
                    actionName = "Flashlight ON",
                    detail = "Device torch has been turned ON.",
                    hindiSummary = "फ़ोन की टॉर्च चालू कर दी गई है।"
                )
            } else {
                DeviceActionResult.Executed(
                    actionName = "Flashlight OFF",
                    detail = "Device torch has been turned OFF.",
                    hindiSummary = "फ़ोन की टॉर्च बंद कर दी गई है।"
                )
            }
        } catch (e: SecurityException) {
            DeviceActionResult.Unavailable(
                actionName = "Flashlight",
                reason = "Torch access was denied by system policy (${e.localizedMessage})."
            )
        } catch (e: Exception) {
            DeviceActionResult.Unavailable(
                actionName = "Flashlight",
                reason = "Unable to toggle flashlight: ${e.localizedMessage ?: "hardware busy"}."
            )
        }
    }
}

package com.example.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.R
import com.example.di.PonyXDependencies
import com.example.integration.PlayerSearchResult
import com.example.integration.TeleportExecutionResult
import com.example.model.PonyXSettings
import com.example.model.SpeedPreset
import com.example.ui.theme.PonyXTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class PonyXOverlayService : Service(), LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {

    companion object {
        const val ACTION_START_OVERLAY = "com.example.action.START_OVERLAY"
        const val ACTION_STOP_OVERLAY = "com.example.action.STOP_OVERLAY"
        private const val NOTIFICATION_CHANNEL_ID = "ponyx_overlay_channel"
        private const val NOTIFICATION_ID = 4096
    }

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateController = SavedStateRegistryController.create(this)
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    private lateinit var windowManager: WindowManager
    private var overlayView: ComposeView? = null
    private var layoutParams: WindowManager.LayoutParams? = null

    private var isExpanded by mutableStateOf(true)
    private var isWindowFocusable by mutableStateOf(false)
    private var teleportQuery by mutableStateOf("")
    private var searchResult by mutableStateOf<PlayerSearchResult>(PlayerSearchResult.Idle)
    private var teleportResult by mutableStateOf<TeleportExecutionResult>(TeleportExecutionResult.Idle)
    private var espNicknameInput by mutableStateOf("")

    override fun onCreate() {
        super.onCreate()
        savedStateController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        createNotificationChannel()
        startAsForeground()

        if (!Settings.canDrawOverlays(this)) {
            stopOverlayAndSelf()
            return
        }

        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        attachOverlayView()
        PonyXDependencies.updateServiceRunning(true)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_OVERLAY -> {
                stopOverlayAndSelf()
                return START_NOT_STICKY
            }
            ACTION_START_OVERLAY, null -> {
                if (!Settings.canDrawOverlays(this)) {
                    stopOverlayAndSelf()
                    return START_NOT_STICKY
                }
                if (overlayView == null) {
                    attachOverlayView()
                }
                PonyXDependencies.updateServiceRunning(true)
            }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        PonyXDependencies.updateServiceRunning(false)
        detachOverlayView()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startAsForeground() {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                getString(R.string.fgs_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.fgs_channel_desc)
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, PonyXOverlayService::class.java).apply {
            action = ACTION_STOP_OVERLAY
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.fgs_notif_title))
            .setContentText(getString(R.string.fgs_notif_text))
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(openPendingIntent)
            .addAction(0, getString(R.string.fgs_action_open), openPendingIntent)
            .addAction(0, getString(R.string.fgs_action_stop), stopPendingIntent)
            .build()
    }

    private fun attachOverlayView() {
        if (overlayView != null) return

        val settingsRepo = PonyXDependencies.getSettingsRepository(this)
        val gameBridge = PonyXDependencies.getGameBridge()

        val windowType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            windowType,
            computeWindowFlags(focusable = false),
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 28
            y = 160
        }
        layoutParams = params

        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setViewTreeLifecycleOwner(this@PonyXOverlayService)
            setViewTreeViewModelStoreOwner(this@PonyXOverlayService)
            setViewTreeSavedStateRegistryOwner(this@PonyXOverlayService)

            setContent {
                val settings by settingsRepo.settingsFlow.collectAsState(initial = PonyXSettings())
                val espTelemetry = gameBridge.evaluateEspState(settings.espEnabled, settings.espTargets)

                PonyXTheme(themeMode = settings.themeMode) {
                    FloatingOverlayContent(
                        settings = settings,
                        isExpanded = isExpanded,
                        isInputFocusable = isWindowFocusable,
                        teleportQuery = teleportQuery,
                        searchResult = searchResult,
                        teleportResult = teleportResult,
                        espNicknameInput = espNicknameInput,
                        espTelemetry = espTelemetry,
                        onDrag = { dx, dy -> updateWindowPosition(dx, dy) },
                        onToggleExpanded = { expand ->
                            isExpanded = expand
                            if (!expand) {
                                updateWindowFocusability(false)
                            }
                        },
                        onCloseOverlay = { stopOverlayAndSelf() },
                        onToggleInputFocus = { focusable ->
                            updateWindowFocusability(focusable)
                        },
                        onSelectSpeedPreset = { preset ->
                            serviceScope.launch {
                                settingsRepo.setSpeed(preset.multiplier, preset)
                            }
                        },
                        onSpeedChange = { multiplier ->
                            serviceScope.launch {
                                settingsRepo.setSpeed(multiplier, SpeedPreset.fromMultiplier(multiplier))
                            }
                        },
                        onTeleportQueryChange = { teleportQuery = it },
                        onSearchPlayer = {
                            searchResult = gameBridge.searchPlayer(teleportQuery)
                            teleportResult = TeleportExecutionResult.Idle
                            updateWindowFocusability(false)
                        },
                        onTriggerTeleport = {
                            val target = when (val res = searchResult) {
                                is PlayerSearchResult.IntegrationUnsupported -> res.queriedNickname
                                is PlayerSearchResult.Resolved -> res.player.nickname
                                else -> teleportQuery
                            }
                            teleportResult = gameBridge.requestTeleport(target)
                        },
                        onEspMasterToggle = { enabled ->
                            serviceScope.launch {
                                settingsRepo.setEspEnabled(enabled)
                            }
                        },
                        onEspNicknameChange = { espNicknameInput = it },
                        onAddEspTarget = {
                            val trimmed = espNicknameInput.trim()
                            if (trimmed.isNotEmpty()) {
                                serviceScope.launch {
                                    settingsRepo.addEspTarget(trimmed, "")
                                    espNicknameInput = ""
                                }
                                updateWindowFocusability(false)
                            }
                        },
                        onRemoveEspTarget = { targetId ->
                            serviceScope.launch {
                                settingsRepo.removeEspTarget(targetId)
                            }
                        },
                        onOpacityChange = { opacity ->
                            serviceScope.launch {
                                settingsRepo.setPanelOpacity(opacity)
                            }
                        },
                        onOpenMainApp = {
                            val openIntent = Intent(this@PonyXOverlayService, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            }
                            startActivity(openIntent)
                        }
                    )
                }
            }
        }

        overlayView = composeView
        windowManager.addView(composeView, params)
    }

    private fun detachOverlayView() {
        overlayView?.let { view ->
            runCatching {
                windowManager.removeView(view)
            }
        }
        overlayView = null
        layoutParams = null
    }

    private fun computeWindowFlags(focusable: Boolean): Int {
        val base = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        return if (focusable) {
            base
        } else {
            base or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        }
    }

    private fun updateWindowFocusability(focusable: Boolean) {
        isWindowFocusable = focusable
        val view = overlayView ?: return
        val params = layoutParams ?: return
        params.flags = computeWindowFlags(focusable)
        runCatching {
            windowManager.updateViewLayout(view, params)
        }
    }

    private fun updateWindowPosition(dx: Float, dy: Float) {
        val view = overlayView ?: return
        val params = layoutParams ?: return
        val displayMetrics = resources.displayMetrics
        val maxX = (displayMetrics.widthPixels - view.width).coerceAtLeast(0)
        val maxY = (displayMetrics.heightPixels - view.height).coerceAtLeast(0)

        params.x = (params.x + dx.roundToInt()).coerceIn(0, maxX)
        params.y = (params.y + dy.roundToInt()).coerceIn(0, maxY)
        runCatching {
            windowManager.updateViewLayout(view, params)
        }
    }

    private fun stopOverlayAndSelf() {
        serviceScope.launch {
            runCatching {
                PonyXDependencies.getSettingsRepository(this@PonyXOverlayService)
                    .setOverlayEnabled(false)
            }
            PonyXDependencies.updateServiceRunning(false)
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }
}

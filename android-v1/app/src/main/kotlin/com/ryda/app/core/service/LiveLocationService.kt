package com.ryda.app.core.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import com.ryda.app.MainActivity
import com.ryda.app.core.auth.TokenDataStore
import com.ryda.app.core.network.ClubRideWebSocketClient
import com.ryda.app.core.network.LiveParticipantLocation
import com.ryda.app.core.network.WsConnectionState
import com.ryda.app.data.repository.RydaRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first

data class SosAlertEvent(
    val eventId: String,
    val userId: Int,
    val displayName: String,
    val lat: Double,
    val lng: Double,
    val accuracy: Float,
    val timestampIso: String,
    val receivedAtMs: Long = System.currentTimeMillis()
)

data class LiveSharingState(
    val isActive: Boolean = false,
    val sessionId: String? = null,
    val clubId: String? = null,
    val sessionTitle: String = "",
    val isSharingOwnLocation: Boolean = true,
    val isSessionPaused: Boolean = false,
    val connectionState: WsConnectionState = WsConnectionState.DISCONNECTED,
    val participantLocations: Map<Int, LiveParticipantLocation> = emptyMap(),
    val lastSessionEvent: String? = null,
    val lastSosAlert: SosAlertEvent? = null
)

class LiveLocationService : Service() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var wsClient: ClubRideWebSocketClient? = null
    private var collectorJob: Job? = null
    private var healthCheckJob: Job? = null
    private var restPollingJob: Job? = null
    private var sessionStartedAtMs: Long = 0L

    @Volatile private var lastLat: Double = 0.0
    @Volatile private var lastLng: Double = 0.0
    @Volatile private var lastSpeedKmh: Double = 0.0
    @Volatile private var lastHeading: Float = 0f
    @Volatile private var hasLastLocation: Boolean = false

    companion object {
        const val CHANNEL_ID = "ryda_live_location_channel"
        const val NOTIFICATION_ID = 1002

        const val ACTION_START = "ACTION_START_LIVE_LOCATION"
        const val ACTION_STOP = "ACTION_STOP_LIVE_LOCATION"
        const val ACTION_SET_SHARING = "ACTION_SET_SHARING"
        const val ACTION_SEND_SOS = "ACTION_SEND_SOS"

        const val EXTRA_SESSION_ID = "EXTRA_SESSION_ID"
        const val EXTRA_CLUB_ID = "EXTRA_CLUB_ID"
        const val EXTRA_SESSION_TITLE = "EXTRA_SESSION_TITLE"
        const val EXTRA_IS_SHARING = "EXTRA_IS_SHARING"
        private const val HEALTH_CHECK_INTERVAL_MS = 45_000L
        private const val REST_POLL_INTERVAL_MS = 6_000L
        private const val MAX_SESSION_DURATION_MS = 12L * 60 * 60 * 1000L

        private val _liveState = MutableStateFlow(LiveSharingState())
        val liveState: StateFlow<LiveSharingState> = _liveState.asStateFlow()

        fun startSharing(
            context: Context,
            sessionId: String,
            sessionTitle: String,
            clubId: String? = null
        ) {
            val intent = Intent(context, LiveLocationService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_SESSION_ID, sessionId)
                putExtra(EXTRA_CLUB_ID, clubId)
                putExtra(EXTRA_SESSION_TITLE, sessionTitle)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun setSharingVisibility(context: Context, isSharing: Boolean) {
            val intent = Intent(context, LiveLocationService::class.java).apply {
                action = ACTION_SET_SHARING
                putExtra(EXTRA_IS_SHARING, isSharing)
            }
            context.startService(intent)
        }

        fun sendSosAlert(context: Context, lat: Double, lng: Double, accuracy: Float = 0f) {
            val intent = Intent(context, LiveLocationService::class.java).apply {
                action = ACTION_SEND_SOS
                putExtra("lat", lat)
                putExtra("lng", lng)
                putExtra("accuracy", accuracy)
            }
            context.startService(intent)
        }

        fun stopSharing(context: Context) {
            val intent = Intent(context, LiveLocationService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        createNotificationChannel()
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                val speedKmh = if (loc.hasSpeed()) loc.speed * 3.6 else 0.0
                val heading = if (loc.hasBearing()) loc.bearing else 0f
                lastLat = loc.latitude
                lastLng = loc.longitude
                lastSpeedKmh = speedKmh
                lastHeading = heading
                hasLastLocation = true

                val state = _liveState.value
                if (state.isActive && state.isSharingOwnLocation && !state.isSessionPaused) {
                    wsClient?.sendLocationUpdate(
                        lat = loc.latitude,
                        lng = loc.longitude,
                        speedKmh = speedKmh,
                        heading = heading,
                        isSharing = true
                    )
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent == null) {
            stopSelf()
            return START_NOT_STICKY
        }
        when (intent.action) {
            ACTION_START -> {
                val sessionId = intent.getStringExtra(EXTRA_SESSION_ID)
                if (sessionId.isNullOrBlank()) {
                    stopSelf()
                    return START_NOT_STICKY
                }
                val title = intent.getStringExtra(EXTRA_SESSION_TITLE) ?: "Club Ride"
                val clubId = intent.getStringExtra(EXTRA_CLUB_ID)
                startLiveSession(sessionId, title, clubId)
            }
            ACTION_SET_SHARING -> {
                val isSharing = intent.getBooleanExtra(EXTRA_IS_SHARING, true)
                _liveState.value = _liveState.value.copy(isSharingOwnLocation = isSharing)
                wsClient?.sendSharingVisibility(isSharing)
            }
            ACTION_SEND_SOS -> {
                val lat = intent.getDoubleExtra("lat", 0.0)
                val lng = intent.getDoubleExtra("lng", 0.0)
                val acc = intent.getFloatExtra("accuracy", 0.0f)
                wsClient?.sendSosAlert(lat, lng, acc)
            }
            ACTION_STOP -> {
                stopLiveSession()
            }
        }
        return START_NOT_STICKY
    }

    @SuppressLint("MissingPermission")
    private fun startLiveSession(sessionId: String, title: String, clubId: String? = null) {
        if (_liveState.value.isActive && _liveState.value.sessionId == sessionId) return

        sessionStartedAtMs = System.currentTimeMillis()
        startForeground(NOTIFICATION_ID, buildNotification("Live Group Location", title))

        serviceScope.launch {
            val token = TokenDataStore.getInstance(applicationContext).tokenFlow.first()
            if (token.isNullOrBlank()) {
                stopLiveSession()
                return@launch
            }
            wsClient?.disconnect()
            val client = ClubRideWebSocketClient(
                sessionId = sessionId,
                authToken = token,
                onSessionEvent = { evt ->
                    when (evt) {
                        "session_completed", "session_cancelled" -> {
                            ClubRideShutdownCoordinator.handleSessionEnd(
                                context = applicationContext,
                                repository = null,
                                clubId = clubId,
                                sessionId = sessionId,
                                isAdminEnding = false
                            )
                            _liveState.value = LiveSharingState(lastSessionEvent = evt)
                        }
                        "session_paused" -> {
                            _liveState.value = _liveState.value.copy(
                                isSessionPaused = true,
                                lastSessionEvent = evt
                            )
                        }
                        "session_resumed" -> {
                            _liveState.value = _liveState.value.copy(
                                isSessionPaused = false,
                                lastSessionEvent = evt
                            )
                        }
                    }
                }
            ).apply {
                onSosAlert = { eventId, userId, displayName, lat, lng, accuracy, timestamp ->
                    _liveState.value = _liveState.value.copy(
                        lastSosAlert = SosAlertEvent(eventId, userId, displayName, lat, lng, accuracy, timestamp)
                    )
                }
            }
            wsClient = client
            _liveState.value = LiveSharingState(
                isActive = true,
                sessionId = sessionId,
                clubId = clubId,
                sessionTitle = title,
                isSharingOwnLocation = true
            )
            client.connect()

            collectorJob?.cancel()
            collectorJob = serviceScope.launch {
                launch {
                    client.connectionState.collect { conn ->
                        _liveState.value = _liveState.value.copy(connectionState = conn)
                    }
                }
                launch {
                    client.participants.collect { wsMap ->
                        val merged = _liveState.value.participantLocations.toMutableMap()
                        wsMap.forEach { (uid, loc) -> merged[uid] = loc }
                        _liveState.value = _liveState.value.copy(participantLocations = merged)
                    }
                }
            }

            // REST polling fallback every 6s when WebSocket is disconnected or missing peers (Bug 1)
            restPollingJob?.cancel()
            restPollingJob = serviceScope.launch {
                val repo = RydaRepository.getInstance(applicationContext)
                while (isActive) {
                    delay(REST_POLL_INTERVAL_MS)
                    val state = _liveState.value
                    if (!state.isActive || clubId.isNullOrBlank()) continue

                    val wsDisconnected = state.connectionState != WsConnectionState.CONNECTED
                    if (wsDisconnected && hasLastLocation && state.isSharingOwnLocation && !state.isSessionPaused) {
                        repo.postClubRideLocation(
                            clubId = clubId,
                            sessionId = sessionId,
                            lat = lastLat,
                            lng = lastLng,
                            speedKmh = lastSpeedKmh,
                            heading = lastHeading,
                            isSharing = true
                        )
                    }

                    if (wsDisconnected || state.participantLocations.isEmpty()) {
                        repo.getClubRideParticipantLocations(clubId, sessionId).onSuccess { resp ->
                            val now = System.currentTimeMillis()
                            val merged = _liveState.value.participantLocations.toMutableMap()
                            resp.participants.forEach { dto ->
                                val existing = merged[dto.userId]
                                // Prefer REST update if no WS entry or existing entry is older than 5s
                                if (existing == null || (now - existing.receivedAtMs) > 5_000L) {
                                    merged[dto.userId] = LiveParticipantLocation(
                                        userId = dto.userId,
                                        username = dto.username,
                                        lat = dto.lat,
                                        lng = dto.lng,
                                        speedKmh = dto.speedKmh,
                                        heading = dto.heading,
                                        timestampIso = dto.timestamp,
                                        receivedAtMs = now
                                    )
                                }
                            }
                            _liveState.value = _liveState.value.copy(participantLocations = merged)
                        }
                    }
                }
            }

            // Periodic REST health check & hard 12h expiry guard (Bug 3)
            healthCheckJob?.cancel()
            healthCheckJob = serviceScope.launch {
                val repo = RydaRepository.getInstance(applicationContext)
                while (isActive) {
                    delay(HEALTH_CHECK_INTERVAL_MS)
                    if (System.currentTimeMillis() - sessionStartedAtMs >= MAX_SESSION_DURATION_MS) {
                        ClubRideShutdownCoordinator.handleSessionEnd(
                            context = applicationContext,
                            repository = null,
                            clubId = clubId,
                            sessionId = sessionId,
                            isAdminEnding = false
                        )
                        _liveState.value = LiveSharingState(lastSessionEvent = "session_expired")
                        break
                    }
                    if (!clubId.isNullOrBlank()) {
                        repo.getClubRideDetail(clubId, sessionId).onSuccess { detail ->
                            when (detail.status) {
                                "COMPLETED", "CANCELLED", "EXPIRED" -> {
                                    ClubRideShutdownCoordinator.handleSessionEnd(
                                        context = applicationContext,
                                        repository = null,
                                        clubId = clubId,
                                        sessionId = sessionId,
                                        isAdminEnding = false
                                    )
                                    _liveState.value = LiveSharingState(
                                        lastSessionEvent = "session_${detail.status.lowercase()}"
                                    )
                                }
                                "PAUSED" -> {
                                    if (!_liveState.value.isSessionPaused) {
                                        _liveState.value = _liveState.value.copy(
                                            isSessionPaused = true,
                                            lastSessionEvent = "session_paused"
                                        )
                                    }
                                }
                                "ACTIVE" -> {
                                    if (_liveState.value.isSessionPaused) {
                                        _liveState.value = _liveState.value.copy(
                                            isSessionPaused = false,
                                            lastSessionEvent = "session_resumed"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        try {
            val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000L)
                .setMinUpdateIntervalMillis(4000L)
                .build()
            fusedLocationClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper())
        } catch (_: SecurityException) {
            stopLiveSession()
        }
    }

    private fun stopLiveSession() {
        try {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        } catch (_: Exception) {}
        collectorJob?.cancel()
        healthCheckJob?.cancel()
        restPollingJob?.cancel()
        wsClient?.disconnect()
        wsClient = null
        _liveState.value = LiveSharingState()
        stopForeground(STOP_FOREGROUND_REMOVE)
        try {
            val notifManager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            notifManager?.cancel(NOTIFICATION_ID)
        } catch (_: Exception) {}
        stopSelf()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Club Ride Live Location",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(title: String, content: String): Notification {
        val openIntent = Intent(this, MainActivity::class.java)
        val pendingOpen = PendingIntent.getActivity(
            this, 0, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentIntent(pendingOpen)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        stopLiveSession()
        serviceScope.cancel()
        super.onDestroy()
    }
}

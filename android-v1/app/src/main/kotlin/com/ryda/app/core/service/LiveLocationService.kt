package com.ryda.app.core.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import java.util.UUID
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

data class OwnSosState(
    val eventId: String,
    val status: String = "ACTIVE",
    val acknowledgedBy: List<String> = emptyList(),
    val isDeliveredToServer: Boolean = false,
    val isRetrying: Boolean = true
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
    val lastSosAlert: SosAlertEvent? = null,
    val activeOwnSos: OwnSosState? = null
)

class LiveLocationService : Service() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var wsClient: ClubRideWebSocketClient? = null
    private var collectorJob: Job? = null
    private var healthCheckJob: Job? = null
    private var restPollingJob: Job? = null
    private var sosRetryJob: Job? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private val seenSosIds = mutableSetOf<String>()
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
        const val ACTION_ACK_SOS = "ACTION_ACK_SOS"
        const val ACTION_RESOLVE_SOS = "ACTION_RESOLVE_SOS"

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

        fun acknowledgeSos(context: Context, sosId: String) {
            val intent = Intent(context, LiveLocationService::class.java).apply {
                action = ACTION_ACK_SOS
                putExtra("sos_id", sosId)
            }
            context.startService(intent)
        }

        fun resolveOwnSos(context: Context, falseAlarm: Boolean = true) {
            val intent = Intent(context, LiveLocationService::class.java).apply {
                action = ACTION_RESOLVE_SOS
                putExtra("false_alarm", falseAlarm)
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
                dispatchReliableSos(lat, lng, acc)
            }
            ACTION_ACK_SOS -> {
                val sosId = intent.getStringExtra("sos_id") ?: return START_NOT_STICKY
                val state = _liveState.value
                val clubId = state.clubId
                val sessionId = state.sessionId
                if (!clubId.isNullOrBlank() && !sessionId.isNullOrBlank()) {
                    serviceScope.launch {
                        RydaRepository.getInstance(applicationContext)
                            .acknowledgeClubRideSos(clubId, sessionId, sosId)
                    }
                }
            }
            ACTION_RESOLVE_SOS -> {
                val falseAlarm = intent.getBooleanExtra("false_alarm", true)
                val state = _liveState.value
                val ownSos = state.activeOwnSos
                val clubId = state.clubId
                val sessionId = state.sessionId
                sosRetryJob?.cancel()
                _liveState.value = state.copy(activeOwnSos = null)
                if (ownSos != null && !clubId.isNullOrBlank() && !sessionId.isNullOrBlank()) {
                    serviceScope.launch {
                        RydaRepository.getInstance(applicationContext)
                            .resolveClubRideSos(clubId, sessionId, ownSos.eventId, falseAlarm)
                    }
                }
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
                    if (eventId.isNotBlank()) seenSosIds.add(eventId)
                    _liveState.value = _liveState.value.copy(
                        lastSosAlert = SosAlertEvent(eventId, userId, displayName, lat, lng, accuracy, timestamp)
                    )
                    showSosBackupNotification(displayName, lat, lng)
                }
                onSosAcknowledged = { eventId, ackNames, status ->
                    val own = _liveState.value.activeOwnSos
                    if (own != null && own.eventId == eventId) {
                        _liveState.value = _liveState.value.copy(
                            activeOwnSos = own.copy(
                                acknowledgedBy = ackNames,
                                status = status,
                                isDeliveredToServer = true,
                                isRetrying = false
                            )
                        )
                    }
                }
                onSosResolved = { eventId, _ ->
                    val currentAlert = _liveState.value.lastSosAlert
                    if (currentAlert != null && currentAlert.eventId == eventId) {
                        _liveState.value = _liveState.value.copy(lastSosAlert = null)
                    }
                    val own = _liveState.value.activeOwnSos
                    if (own != null && own.eventId == eventId) {
                        _liveState.value = _liveState.value.copy(activeOwnSos = null)
                    }
                }
            }
            wsClient = client
            registerNetworkCallback()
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

                    // Poll SOS events as backup for dead zones & ack updates
                    repo.getClubRideSosEvents(clubId, sessionId).onSuccess { events ->
                        val ownSos = _liveState.value.activeOwnSos
                        if (ownSos != null) {
                            val serverOwn = events.firstOrNull { it.id == ownSos.eventId }
                            if (serverOwn != null) {
                                if (serverOwn.status == "RESOLVED" || serverOwn.status == "CANCELLED") {
                                    _liveState.value = _liveState.value.copy(activeOwnSos = null)
                                } else {
                                    val ackNames = serverOwn.acknowledgedBy.map { it.displayName.ifBlank { it.username } }
                                    _liveState.value = _liveState.value.copy(
                                        activeOwnSos = ownSos.copy(
                                            status = serverOwn.status,
                                            acknowledgedBy = ackNames,
                                            isDeliveredToServer = true,
                                            isRetrying = false
                                        )
                                    )
                                }
                            }
                        }

                        val currentUsername = repo.riderProfile.value.username
                        val activeIncoming = events.firstOrNull {
                            (it.status == "ACTIVE" || it.status == "ACKNOWLEDGED") &&
                                !it.username.equals(currentUsername, ignoreCase = true)
                        }
                        if (activeIncoming != null && seenSosIds.add(activeIncoming.id)) {
                            val disp = activeIncoming.displayName.ifBlank { activeIncoming.username }
                            _liveState.value = _liveState.value.copy(
                                lastSosAlert = SosAlertEvent(
                                    eventId = activeIncoming.id,
                                    userId = activeIncoming.userId,
                                    displayName = disp,
                                    lat = activeIncoming.lat,
                                    lng = activeIncoming.lng,
                                    accuracy = activeIncoming.accuracy,
                                    timestampIso = activeIncoming.timestamp
                                )
                            )
                            showSosBackupNotification(disp, activeIncoming.lat, activeIncoming.lng)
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

    private fun dispatchReliableSos(lat: Double, lng: Double, accuracy: Float) {
        val state = _liveState.value
        val eventId = UUID.randomUUID().toString()
        _liveState.value = state.copy(
            activeOwnSos = OwnSosState(
                eventId = eventId,
                status = "ACTIVE",
                acknowledgedBy = emptyList(),
                isDeliveredToServer = false,
                isRetrying = true
            )
        )
        wsClient?.sendSosAlert(lat, lng, accuracy, eventId)

        val clubId = state.clubId
        val sessionId = state.sessionId
        if (clubId.isNullOrBlank() || sessionId.isNullOrBlank()) return

        sosRetryJob?.cancel()
        sosRetryJob = serviceScope.launch {
            val repo = RydaRepository.getInstance(applicationContext)
            val backoffDelays = listOf(0L, 1500L, 3000L, 6000L, 10_000L, 15_000L)
            for (delayMs in backoffDelays) {
                if (delayMs > 0L) delay(delayMs)
                if (_liveState.value.activeOwnSos?.eventId != eventId) return@launch
                val res = repo.triggerClubRideSos(clubId, sessionId, eventId, lat, lng, accuracy)
                if (res.isSuccess) {
                    val dto = res.getOrNull()
                    val ackNames = dto?.acknowledgedBy?.map { it.displayName.ifBlank { it.username } } ?: emptyList()
                    val currentOwn = _liveState.value.activeOwnSos
                    if (currentOwn != null && currentOwn.eventId == eventId) {
                        _liveState.value = _liveState.value.copy(
                            activeOwnSos = currentOwn.copy(
                                isDeliveredToServer = true,
                                isRetrying = false,
                                acknowledgedBy = ackNames,
                                status = dto?.status ?: currentOwn.status
                            )
                        )
                    }
                    return@launch
                }
            }
            val currentOwn = _liveState.value.activeOwnSos
            if (currentOwn != null && currentOwn.eventId == eventId) {
                _liveState.value = _liveState.value.copy(
                    activeOwnSos = currentOwn.copy(isRetrying = false)
                )
            }
        }
    }

    private fun showSosBackupNotification(displayName: String, lat: Double, lng: Double) {
        try {
            val mgr = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val sosChannelId = "ryda_sos_urgent_channel"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val ch = NotificationChannel(
                    sosChannelId,
                    "Emergency SOS Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { enableVibration(true) }
                mgr.createNotificationChannel(ch)
            }
            val openIntent = Intent(this, MainActivity::class.java)
            val pendingOpen = PendingIntent.getActivity(
                this, 1003, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notif = NotificationCompat.Builder(this, sosChannelId)
                .setContentTitle("🚨 RIDER SOS: $displayName")
                .setContentText("Needs help at (${String.format(java.util.Locale.US, "%.4f", lat)}, ${String.format(java.util.Locale.US, "%.4f", lng)})")
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingOpen)
                .build()
            mgr.notify(1003, notif)
        } catch (_: Exception) {}
    }

    private fun registerNetworkCallback() {
        try {
            val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
            networkCallback?.let { runCatching { cm.unregisterNetworkCallback(it) } }
            val cb = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    if (_liveState.value.isActive && _liveState.value.connectionState != WsConnectionState.CONNECTED) {
                        wsClient?.reconnectNow()
                    }
                }
            }
            networkCallback = cb
            val req = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            cm.registerNetworkCallback(req, cb)
        } catch (_: Exception) {}
    }

    private fun stopLiveSession() {
        try {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        } catch (_: Exception) {}
        networkCallback?.let { cb ->
            runCatching {
                val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                cm?.unregisterNetworkCallback(cb)
            }
        }
        networkCallback = null
        collectorJob?.cancel()
        healthCheckJob?.cancel()
        restPollingJob?.cancel()
        sosRetryJob?.cancel()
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

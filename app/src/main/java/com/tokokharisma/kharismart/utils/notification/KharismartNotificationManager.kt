package com.tokokharisma.kharismart.utils.notification

import com.tokokharisma.kharismart.ui.components.NotificationType
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Data model untuk event notifikasi global Kharismart.
 */
data class NotificationEvent(
    val id: Long = System.currentTimeMillis(),
    val message: String,
    val type: NotificationType? = null,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
    val durationMillis: Long = 3500L
)

/**
 * Centralized In-App Notification Hub untuk Kharismart Mobile.
 * Mengelola antrean dan penayangan kartu notifikasi mengambang (popup) di layer aplikasi teratas,
 * persisten melintasi navigasi antar-layar dan transisi state.
 */
object KharismartNotificationManager {
    private val _events = MutableSharedFlow<NotificationEvent>(
        extraBufferCapacity = 16,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val events = _events.asSharedFlow()

    /**
     * Memancarkan event notifikasi ke seluruh aplikasi.
     */
    fun emit(
        message: String,
        type: NotificationType? = null,
        actionLabel: String? = null,
        durationMillis: Long = 3500L,
        onAction: (() -> Unit)? = null
    ) {
        if (message.isBlank()) return
        _events.tryEmit(
            NotificationEvent(
                id = System.currentTimeMillis(),
                message = message,
                type = type,
                actionLabel = actionLabel,
                durationMillis = durationMillis,
                onAction = onAction
            )
        )
    }

    /**
     * Menampilkan notifikasi sukses (hijau).
     */
    fun showSuccess(message: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
        emit(message, NotificationType.SUCCESS, actionLabel, onAction = onAction)
    }

    /**
     * Menampilkan notifikasi error/kegagalan (merah).
     */
    fun showError(message: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
        emit(message, NotificationType.ERROR, actionLabel, onAction = onAction)
    }

    /**
     * Menampilkan notifikasi peringatan (oranye/kuning).
     */
    fun showWarning(message: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
        emit(message, NotificationType.WARNING, actionLabel, onAction = onAction)
    }

    /**
     * Menampilkan notifikasi informasi umum (biru Kharismart).
     */
    fun showInfo(message: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
        emit(message, NotificationType.INFO, actionLabel, onAction = onAction)
    }
}

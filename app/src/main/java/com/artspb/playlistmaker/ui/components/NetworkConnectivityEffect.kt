package com.artspb.playlistmaker.ui.components

import android.content.IntentFilter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.artspb.playlistmaker.util.NetworkBroadcastReceiver

/**
 * Переиспользуемый Compose-эффект для отслеживания потери интернет-соединения
 * на экранах «Поиск» и «Аудиоплеер» (регистрация в ON_RESUME и отписка в ON_PAUSE).
 */
@Composable
fun NetworkConnectivityEffect() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val receiver = remember { NetworkBroadcastReceiver() }

    DisposableEffect(lifecycleOwner, context) {
        var isRegistered = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    if (!isRegistered) {
                        ContextCompat.registerReceiver(
                            context,
                            receiver,
                            IntentFilter(NetworkBroadcastReceiver.ACTION_CONNECTIVITY_CHANGE),
                            ContextCompat.RECEIVER_NOT_EXPORTED
                        )
                        isRegistered = true
                    }
                }
                Lifecycle.Event.ON_PAUSE -> {
                    if (isRegistered) {
                        context.unregisterReceiver(receiver)
                        isRegistered = false
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (isRegistered) {
                context.unregisterReceiver(receiver)
            }
        }
    }
}

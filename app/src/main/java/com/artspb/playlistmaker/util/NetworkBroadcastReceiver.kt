package com.artspb.playlistmaker.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.Toast
import com.artspb.playlistmaker.R

/**
 * Мой `BroadcastReceiver` для отслеживания потери интернет-соединения.
 *
 * Почему я сделал именно так:
 * 1. Система присылает широковещательное сообщение `android.net.conn.CONNECTIVITY_CHANGE` при любом изменении сети,
 *    поэтому внутри `onReceive()` я дополнительно проверяю доступность интернета через `ConnectivityManager`.
 * 2. Если сети нет (`!isConnected(context)`), показываю Toast-сообщение «Отсутствует подключение к интернету».
 * 3. Ресивер динамически регистрируется в `onResume()` и отписывается в `onPause()` только на экранах
 *    «Поиск» и «Аудиоплеер», чтобы уведомление не всплывало на других экранах или когда приложение свёрнуто.
 */
class NetworkBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context != null && intent?.action == ACTION_CONNECTIVITY_CHANGE) {
            if (!isConnected(context)) {
                Toast.makeText(context, R.string.no_internet_connection, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun isConnected(context: Context): Boolean {
        val connectivityManager = context.getSystemService(
            Context.CONNECTIVITY_SERVICE
        ) as ConnectivityManager
        val capabilities = connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
        if (capabilities != null) {
            when {
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> return true
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> return true
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> return true
            }
        }
        return false
    }

    companion object {
        const val ACTION_CONNECTIVITY_CHANGE = "android.net.conn.CONNECTIVITY_CHANGE"
    }
}

package com.qrn.core.connectivity

import kotlinx.coroutines.flow.Flow

enum class ConnectivityStatus { AVAILABLE, UNAVAILABLE }

interface IConnectivityObserver {
    fun observe(): Flow<ConnectivityStatus>
}

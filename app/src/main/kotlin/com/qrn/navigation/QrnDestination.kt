package com.qrn.navigation

sealed class QrnDestination(val route: String) {
    object Dashboard : QrnDestination("dashboard")
    object History   : QrnDestination("history")
    object Settings  : QrnDestination("settings")
}

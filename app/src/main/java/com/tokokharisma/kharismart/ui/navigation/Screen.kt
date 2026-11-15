package com.tokokharisma.kharismart.ui.navigation

sealed class Screen(val route: String) {
    object Lock : Screen("lock_screen")
    object Dashboard : Screen("dashboard_screen")
    object Pos : Screen("pos_screen")
    object Inventory : Screen("inventory_screen")
    object Finance : Screen("finance_screen")
    object DebtLedger : Screen("debt_ledger_screen")
    object History : Screen("history_screen")
    object Settings : Screen("settings_screen")
}

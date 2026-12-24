package com.tokokharisma.kharismart.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash_screen")
    object Lock : Screen("lock_screen")
    object Dashboard : Screen("dashboard_screen")
    object Pos : Screen("pos_screen")
    object Inventory : Screen("inventory_screen")
    object AddProduct : Screen("add_product_screen")
    object EditProduct : Screen("edit_product_screen/{productId}") {
        fun createRoute(productId: Long) = "edit_product_screen/$productId"
    }
    object ProductDetail : Screen("product_detail_screen/{productId}") {
        fun createRoute(productId: Long) = "product_detail_screen/$productId"
    }
    object Finance : Screen("finance_screen")
    object DebtLedger : Screen("debt_ledger_screen")
    object History : Screen("history_screen")
    object Settings : Screen("settings_screen")
    object StaffManagement : Screen("staff_management_screen")
    object StoreMenu : Screen("store_menu_screen")
    object RestockPlanner : Screen("restock_planner_screen")
    object CategoryRevenue : Screen("category_revenue_screen")
    object BookClosing : Screen("book_closing_screen")
}

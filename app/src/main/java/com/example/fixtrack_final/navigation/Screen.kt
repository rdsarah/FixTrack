package com.example.fixtrack_final.navigation

sealed class Screen(val route: String, val title: String = "") {
    object Login : Screen("login", "Login")
    object Register : Screen("register", "Register")
    object ResidentMain : Screen("resident_main", "Resident Main")

    // Resident Bottom Navigation Tabs
    object ResidentHome : Screen("resident_home", "Home")
    object ResidentRequests : Screen("resident_requests", "Requests")
    object ResidentAlerts : Screen("resident_alerts", "Alerts")
    object ResidentProfile : Screen("resident_profile", "Profile")

    // Resident Request Form & Details
    object NewRequest : Screen("new_request", "New Request")

    object RequestDetail : Screen("request_detail/{requestId}", "Request Details") {
        fun createRoute(requestId: String) = "request_detail/$requestId"
    }

    object TrackRequest : Screen("track_request/{requestId}", "Track Request") {
        fun createRoute(requestId: String) = "track_request/$requestId"
    }

    // Staff Screens
    object StaffLogin : Screen("staff_login", "Staff Login")
    object StaffMain : Screen("staff_main", "Staff Main")
    object StaffDashboard : Screen("staff_dashboard", "Dashboard")
    object StaffTasks : Screen("staff_tasks", "Tasks")
    object StaffTaskHistory : Screen("staff_task_history", "History")
    object StaffProfile : Screen("staff_profile", "Profile")

    object StaffTaskDetail : Screen("staff_task_detail/{requestId}", "Task Details") {
        fun createRoute(requestId: String) = "staff_task_detail/$requestId"
    }

    object StaffUpdateStatus : Screen("staff_update_status/{requestId}", "Update Task Status") {
        fun createRoute(requestId: String) = "staff_update_status/$requestId"
    }

    object StaffCompleteTask : Screen("staff_complete_task/{requestId}", "Complete Task") {
        fun createRoute(requestId: String) = "staff_complete_task/$requestId"
    }
}

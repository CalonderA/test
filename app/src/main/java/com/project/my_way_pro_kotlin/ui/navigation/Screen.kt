package com.project.my_way_pro_kotlin.ui.navigation

sealed class Screen(val route: String) {
    object Auth : Screen("auth")
    object Otp : Screen("otp?email={email}&password={password}") {
        fun createRoute(email: String, password: String): String {
            val encodedEmail = java.net.URLEncoder.encode(email, "UTF-8")
            val encodedPassword = java.net.URLEncoder.encode(password, "UTF-8")
            return "otp?email=$encodedEmail&password=$encodedPassword"
        }
    }
    object Main : Screen("main")
    object Profile : Screen("profile")
    object Habits : Screen("habits")
    object Professions : Screen("professions")
    object ProfessionTasks : Screen("profession_tasks?professionId={professionId}&professionName={professionName}") {
        fun createRoute(professionId: String, professionName: String): String {
            val encodedId = java.net.URLEncoder.encode(professionId, "UTF-8")
            val encodedName = java.net.URLEncoder.encode(professionName, "UTF-8")
            return "profession_tasks?professionId=$encodedId&professionName=$encodedName"
        }
    }
    object Events : Screen("events")
    object EventDetail : Screen("event_detail?payload={payload}") {
        fun createRoute(encodedPayload: String): String = "event_detail?payload=$encodedPayload"
    }
    object Badges : Screen("badges")
    object Diary : Screen("diary")
}


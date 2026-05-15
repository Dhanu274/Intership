package com.surakshasetu.v2.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object Signup : Screen("signup")
    object Dashboard : Screen("dashboard")
    object GuardianNetwork : Screen("guardian_network")
    object ResponseGrid : Screen("response_grid")
    object EmergencyMap : Screen("emergency_map")
    object ResponderRegistration : Screen("responder_registration")
    object AIDashboard : Screen("ai_dashboard")
}


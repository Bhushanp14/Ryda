package com.ryda.app.ui.screens.help

data class HelpGuide(
    val id: String,
    val title: String,
    val category: String,
    val summary: String,
    val content: List<String>
)

object HelpGuidesRepository {
    val guides = listOf(
        HelpGuide(
            id = "getting_started",
            title = "Getting Started with RYDA",
            category = "Basics",
            summary = "Learn how to set up your rider profile, add a motorcycle, and record your first ride.",
            content = listOf(
                "Welcome to RYDA, the offline-first motorcycle ride tracker.",
                "1. Complete your rider profile setup during first-time onboarding with your display name and 18+ age eligibility confirmation.",
                "2. Add your motorcycle in the Digital Garage (optional).",
                "3. Head to the Home tab and tap 'START RIDE' or use the central floating action button (FAB) to open the Ride HUD."
            )
        ),
        HelpGuide(
            id = "offline_tracking",
            title = "Offline Tracking & GPS Persistence",
            category = "Tracking",
            summary = "RYDA records your motorcycle routes even when you have zero mobile network coverage.",
            content = listOf(
                "RYDA is designed specifically for remote mountain passes, ghats, and areas with dead cellular zones.",
                "• All GPS coordinates, speeds, and timestamps are saved directly to your phone's local SQLite database.",
                "• When you return to cellular coverage, RYDA's background SyncCoordinator automatically synchronizes your rides to the cloud.",
                "• Your offline rides are 100% secure and isolated to your account."
            )
        ),
        HelpGuide(
            id = "battery_optimization",
            title = "Battery Optimization & WakeLock",
            category = "Tracking",
            summary = "Prevent phone operating systems from killing background GPS tracking during long rides.",
            content = listOf(
                "When your phone screen is turned off for extended periods, aggressive battery managers on Android (Samsung, Xiaomi, Vivo, Oppo) may throttle location updates.",
                "• RYDA uses a system Partial WakeLock during active rides to keep GPS sampling alive.",
                "• For multi-hour tours, open RYDA Settings and grant 'Unrestricted Battery Usage' or disable battery optimization for RYDA.",
                "• On Vivo/Xiaomi devices, enable 'High Background Power Consumption' and allow 'Autostart'."
            )
        ),
        HelpGuide(
            id = "ride_share_studio",
            title = "Ride Share Studio & Exports",
            category = "Sharing",
            summary = "Generate and export telemetry route cards as transparent PNGs or vector SVGs.",
            content = listOf(
                "Open any completed ride from your Ride History and tap 'Share Studio'.",
                "• Customize graphic styles (Transparent, Carbon, Stark).",
                "• Choose layout templates (Hero Card, HUD Banner, Compact).",
                "• Save transparent PNGs directly to your Photos gallery or vector SVGs to Downloads."
            )
        ),
        HelpGuide(
            id = "digital_garage",
            title = "Digital Garage & Motorcycles",
            category = "Garage",
            summary = "Organize your motorcycle fleet, track mileage per bike, and set primary rides.",
            content = listOf(
                "Access the Digital Garage from your Profile or Home screen.",
                "• Add make, model, year, engine CC, and nickname.",
                "• Set your primary touring motorcycle so new rides automatically link to it.",
                "• View lifetime statistics and mileage per motorcycle."
            )
        ),
        HelpGuide(
            id = "club_rides",
            title = "Club Rides & Live Group Tracking",
            category = "Community",
            summary = "Ride together in real-time with motorcycle club members.",
            content = listOf(
                "Join or create motorcycle clubs in the Clubs tab.",
                "• Start or join a Club Ride session to share live telemetry with your riding group.",
                "• View active riders on the interactive group map during group tours.",
                "• SOS emergency broadcast alerts notify club members instantly if assistance is needed."
            )
        ),
        HelpGuide(
            id = "privacy_deletion",
            title = "Privacy Settings & Account Deletion",
            category = "Account",
            summary = "Manage your data privacy, profile visibility, and permanent account deletion.",
            content = listOf(
                "• Control whether your profile and rides are public or private in Settings.",
                "• You can permanently delete your account and all associated telemetry records at any time via Profile Settings ➔ Account & Security ➔ Delete Account.",
                "• Deletion immediately cascades to remote servers and purges physical media files (avatars, ride photos) from storage."
            )
        ),
        HelpGuide(
            id = "faq",
            title = "Frequently Asked Questions",
            category = "FAQ",
            summary = "Common questions regarding RYDA beta testing and features.",
            content = listOf(
                "Q: Is RYDA free during beta?",
                "A: Yes, RYDA is 100% free for accepted beta testers.",
                "Q: Does RYDA track me when not recording?",
                "A: Never. Location tracking is active only when you explicitly start a ride.",
                "Q: How do I report a bug?",
                "A: Tap the blue floating support button in the bottom-right corner anywhere in the app to submit bug reports or feedback."
            )
        )
    )
}

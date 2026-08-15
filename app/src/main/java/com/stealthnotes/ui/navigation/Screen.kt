package com.stealthnotes.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Main : Screen("main")
    object NotesHome : Screen("notes_home")
    object NoteEditor : Screen("note_editor/{noteId}/{isLocked}") {
        fun createRoute(noteId: Long = -1L, isLocked: Boolean = false) = "note_editor/$noteId/$isLocked"
    }
    object PermissionSetup : Screen("permission_setup")
    object PasswordSetup : Screen("password_setup/{isChangeMode}") {
        fun createRoute(isChangeMode: Boolean = false) = "password_setup/$isChangeMode"
    }
    object ConfirmPassword : Screen("confirm_password/{pin}/{isChangeMode}") {
        fun createRoute(pin: String, isChangeMode: Boolean = false) = "confirm_password/$pin/$isChangeMode"
    }
    // RecoveryQuestion receives the confirmed pin to pass it to completeSetup()
    object RecoveryQuestion : Screen("recovery_question/{pin}") {
        fun createRoute(pin: String) = "recovery_question/$pin"
    }
    data object AppLock : Screen("app_lock")
    data object UsagePermission : Screen("usage_permission")
    
    object AppLockPinGate : Screen("app_lock_pin_gate/{packageName}/{isWatchdog}") {
        fun createRoute(packageName: String, isWatchdog: Boolean) = "app_lock_pin_gate/$packageName/$isWatchdog"
    }
    object Vault : Screen("vault")
    object VaultSettings : Screen("vault_settings")
    object NotesSettings : Screen("notes_settings")
    object SettingsPinGate : Screen("settings_pin_gate")
    object PasswordGate : Screen("password_gate/{destination}") {
        fun createRoute(destination: String) = "password_gate/$destination"
    }
    object DataRecovery : Screen("data_recovery")
    
    // Gallery
    object HiddenGallery : Screen("hidden_gallery")
    object PhotoViewer : Screen("photo_viewer/{mediaId}") {
        fun createRoute(mediaId: Long) = "photo_viewer/$mediaId"
    }
    object VideoPlayer : Screen("video_player/{mediaId}") {
        fun createRoute(mediaId: Long) = "video_player/$mediaId"
    }
    
    // Notes Import
    object ImportNotes : Screen("import_notes")
    
    // Documents
    object DocumentVault : Screen("document_vault")
    object PdfViewer : Screen("pdf_viewer/{documentId}") {
        fun createRoute(documentId: Long) = "pdf_viewer/$documentId"
    }
}

package tools.mo3ta.salo.notification

actual object KhatmaReminderScheduler {
  actual fun apply(enabled: Boolean, hourCairo: Int, minuteCairo: Int) {
    // Local khatma reminders are Android-only for now; iOS uses UNUserNotificationCenter elsewhere.
  }
}
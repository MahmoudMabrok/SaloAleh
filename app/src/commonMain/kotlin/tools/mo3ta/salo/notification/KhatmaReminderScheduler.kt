package tools.mo3ta.salo.notification

expect object KhatmaReminderScheduler {
    fun apply(enabled: Boolean, hourCairo: Int, minuteCairo: Int)
}
package tools.mo3ta.salo.data.referral

import android.content.Context
import com.android.installreferrer.api.InstallReferrerClient
import com.android.installreferrer.api.InstallReferrerStateListener
import tools.mo3ta.salo.domain.InstallReferrerParser

object InstallReferrerHelper {

    fun checkInstallReferrer(
        context: Context,
        referralStore: ReferralStore,
        onGroupInviteFromReferrer: (String) -> Unit = {},
        onReferralFromReferrer: (String) -> Unit = {},
    ) {
        if (referralStore.isInstallReferrerChecked()) return

        val client = InstallReferrerClient.newBuilder(context).build()
        client.startConnection(object : InstallReferrerStateListener {
            override fun onInstallReferrerSetupFinished(responseCode: Int) {
                if (responseCode != InstallReferrerClient.InstallReferrerResponse.OK) {
                    referralStore.markInstallReferrerChecked()
                    client.endConnection()
                    return
                }
                try {
                    val referrer = client.installReferrer.installReferrer ?: ""
                    val groupCode = InstallReferrerParser.extractGroupInviteCode(referrer)
                    if (groupCode != null) {
                        referralStore.savePendingGroupInviteCode(groupCode)
                        onGroupInviteFromReferrer(groupCode)
                    } else if (!referralStore.isReferralApplied()) {
                        val code = InstallReferrerParser.extractReferralCode(referrer)
                        if (code != null && referralStore.getPendingReferralCode() == null) {
                            referralStore.savePendingReferralCode(code)
                            onReferralFromReferrer(code)
                        }
                    }
                } catch (_: Exception) {
                    // Ignore failures — best effort
                } finally {
                    referralStore.markInstallReferrerChecked()
                    client.endConnection()
                }
            }

            override fun onInstallReferrerServiceDisconnected() {}
        })
    }
}
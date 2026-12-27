package com.northfield.beatweave.data.billing

object BeatWeaveProductIds {
    const val PRO_MONTHLY = "beatweave_pro_monthly"
    const val PRO_YEARLY = "beatweave_pro_yearly"
    const val PRO_LIFETIME = "beatweave_pro_lifetime"

    val subscriptionIds = listOf(PRO_MONTHLY, PRO_YEARLY)
    val inAppIds = listOf(PRO_LIFETIME)
}

enum class PurchaseStatus {
    IDLE,
    PENDING,
    PURCHASED,
    RESTORED,
    ERROR,
}

data class BillingPlanUi(
    val productId: String,
    val title: String,
    val subtitle: String,
    val formattedPrice: String,
    val isBestValue: Boolean,
    val isLifetime: Boolean,
)

data class BillingUiState(
    val isStoreReady: Boolean = false,
    val isProPurchased: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val purchaseStatus: PurchaseStatus = PurchaseStatus.IDLE,
    val statusMessage: String? = null,
    val plans: List<BillingPlanUi> = defaultFallbackPlans(),
) {
    companion object {
        fun defaultFallbackPlans(): List<BillingPlanUi> = listOf(
            BillingPlanUi(
                productId = BeatWeaveProductIds.PRO_YEARLY,
                title = "Annual Studio Pro",
                subtitle = "Billed yearly · Save 48% · Full AI Auditor & Sync",
                formattedPrice = "$24.99 / yr",
                isBestValue = true,
                isLifetime = false,
            ),
            BillingPlanUi(
                productId = BeatWeaveProductIds.PRO_MONTHLY,
                title = "Monthly Studio Pro",
                subtitle = "Flexible monthly subscription · Cancel anytime",
                formattedPrice = "$3.99 / mo",
                isBestValue = false,
                isLifetime = false,
            ),
            BillingPlanUi(
                productId = BeatWeaveProductIds.PRO_LIFETIME,
                title = "Lifetime Foundry Unlock",
                subtitle = "One-time purchase · Own BeatWeave Pro forever",
                formattedPrice = "$49.99",
                isBestValue = false,
                isLifetime = true,
            ),
        )
    }
}

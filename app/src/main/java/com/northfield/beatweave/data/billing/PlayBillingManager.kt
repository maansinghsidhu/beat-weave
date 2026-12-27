package com.northfield.beatweave.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

interface BillingGateway {
    val billingState: StateFlow<BillingUiState>
    fun startConnection()
    fun refreshPurchases(fromRestoreButton: Boolean = false)
    fun launchPurchase(activity: Activity, productId: String)
    fun clearStatusMessage()
}

class PlayBillingManager(
    context: Context,
) : BillingGateway,
    PurchasesUpdatedListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _billingState = MutableStateFlow(BillingUiState())
    override val billingState: StateFlow<BillingUiState> = _billingState.asStateFlow()

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .enableAutoServiceReconnection()
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .setListener(this)
        .build()

    override fun startConnection() {
        if (billingClient.isReady) {
            queryAllProducts()
            refreshPurchases(fromRestoreButton = false)
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(billingResult: BillingResult) {
                        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            _billingState.update { it.copy(isStoreReady = true) }
                            queryAllProducts()
                            refreshPurchases(fromRestoreButton = false)
                        } else {
                            _billingState.update { it.copy(isStoreReady = false) }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _billingState.update { it.copy(isStoreReady = false) }
                    }
                },
            )
        }
    }

    override fun refreshPurchases(fromRestoreButton: Boolean) {
        if (!billingClient.isReady) {
            if (fromRestoreButton) {
                _billingState.update {
                    it.copy(
                        purchaseStatus = PurchaseStatus.ERROR,
                        statusMessage = "Google Play Store billing is unavailable offline.",
                    )
                }
            }
            return
        }

        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val inAppParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        billingClient.queryPurchasesAsync(subsParams) { subsResult, subsPurchases ->
            billingClient.queryPurchasesAsync(inAppParams) { inAppResult, inAppPurchases ->
                val allPurchases = buildList {
                    if (subsResult.responseCode == BillingClient.BillingResponseCode.OK) addAll(subsPurchases)
                    if (inAppResult.responseCode == BillingClient.BillingResponseCode.OK) addAll(inAppPurchases)
                }
                reconcilePurchases(allPurchases, fromRestoreButton)
            }
        }
    }

    override fun launchPurchase(activity: Activity, productId: String) {
        if (!billingClient.isReady) {
            _billingState.update {
                it.copy(
                    purchaseStatus = PurchaseStatus.ERROR,
                    statusMessage = "Google Play Store is not connected on this device.",
                )
            }
            return
        }
        val details = productDetailsMap[productId]
        if (details == null) {
            _billingState.update {
                it.copy(
                    purchaseStatus = PurchaseStatus.ERROR,
                    statusMessage = "Product $productId is not loaded yet. Please retry.",
                )
            }
            queryAllProducts()
            return
        }
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken != null) {
                productParamsBuilder.setOfferToken(offerToken)
            }
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _billingState.update {
                it.copy(
                    purchaseStatus = PurchaseStatus.ERROR,
                    statusMessage = result.debugMessage.ifBlank { "Unable to launch Google Play checkout." },
                )
            }
        }
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                reconcilePurchases(purchases.orEmpty(), fromRestoreButton = false)
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _billingState.update {
                    it.copy(
                        purchaseStatus = PurchaseStatus.IDLE,
                        statusMessage = "Purchase cancelled.",
                    )
                }
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                refreshPurchases(fromRestoreButton = true)
            }
            else -> {
                _billingState.update {
                    it.copy(
                        purchaseStatus = PurchaseStatus.ERROR,
                        statusMessage = billingResult.debugMessage.ifBlank { "Google Play purchase error." },
                    )
                }
            }
        }
    }

    override fun clearStatusMessage() {
        _billingState.update { it.copy(statusMessage = null) }
    }

    private fun queryAllProducts() {
        val subsList = BeatWeaveProductIds.subscriptionIds.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val inAppList = BeatWeaveProductIds.inAppIds.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }

        billingClient.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(subsList).build(),
        ) { result, queryResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                queryResult.productDetailsList.forEach { productDetailsMap[it.productId] = it }
                updatePlanPricing()
            }
        }

        billingClient.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(inAppList).build(),
        ) { result, queryResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                queryResult.productDetailsList.forEach { productDetailsMap[it.productId] = it }
                updatePlanPricing()
            }
        }
    }

    private fun updatePlanPricing() {
        val defaults = BillingUiState.defaultFallbackPlans()
        val updated = defaults.map { fallback ->
            val details = productDetailsMap[fallback.productId] ?: return@map fallback
            val livePrice = when (details.productType) {
                BillingClient.ProductType.SUBS -> {
                    details.subscriptionOfferDetails
                        ?.firstOrNull()
                        ?.pricingPhases
                        ?.pricingPhaseList
                        ?.firstOrNull()
                        ?.formattedPrice
                }
                else -> details.oneTimePurchaseOfferDetails?.formattedPrice
            }
            if (livePrice.isNullOrBlank()) fallback else fallback.copy(formattedPrice = livePrice)
        }
        _billingState.update { it.copy(plans = updated) }
    }

    private fun reconcilePurchases(
        purchases: List<Purchase>,
        fromRestoreButton: Boolean,
    ) {
        val ownedIds = setOf(
            BeatWeaveProductIds.PRO_MONTHLY,
            BeatWeaveProductIds.PRO_YEARLY,
            BeatWeaveProductIds.PRO_LIFETIME,
        )
        val matching = purchases.filter { p -> p.products.any { it in ownedIds } }
        val hasPurchased = matching.any { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        val hasPending = matching.any { it.purchaseState == Purchase.PurchaseState.PENDING }

        matching
            .filter { it.purchaseState == Purchase.PurchaseState.PURCHASED && !it.isAcknowledged }
            .forEach { purchase ->
                val params = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                scope.launch {
                    billingClient.acknowledgePurchase(params) { }
                }
            }

        val status = when {
            hasPurchased && fromRestoreButton -> PurchaseStatus.RESTORED
            hasPurchased -> PurchaseStatus.PURCHASED
            hasPending -> PurchaseStatus.PENDING
            else -> PurchaseStatus.IDLE
        }

        val msg = when {
            hasPurchased && fromRestoreButton -> "Pro entitlement restored from Google Play."
            hasPending -> "Purchase is pending payment confirmation. Pro unlocks once cleared."
            fromRestoreButton && !hasPurchased -> "No active BeatWeave Pro purchase found for this Google account."
            else -> null
        }

        _billingState.update {
            it.copy(
                isProPurchased = hasPurchased,
                hasPendingPurchase = hasPending,
                purchaseStatus = status,
                statusMessage = msg ?: it.statusMessage,
            )
        }
    }
}

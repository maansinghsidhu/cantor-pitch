package com.northfield.cantorpitch.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.cantorpitch.BuildConfig
import com.northfield.cantorpitch.domain.model.AppTier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PlayBillingRepository(
    context: Context,
) : PurchasesUpdatedListener {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private val productDetailsCache = mutableMapOf<String, ProductDetails>()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build(),
        )
        .enableAutoServiceReconnection()
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            queryCatalogAndPurchases()
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                            _state.update { it.copy(isConnected = true, notice = BillingNotice.NONE) }
                            queryCatalogAndPurchases()
                        } else {
                            _state.update { it.copy(isConnected = false) }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _state.update { it.copy(isConnected = false) }
                    }
                },
            )
        }
    }

    fun onAppResumed() {
        if (billingClient.isReady) {
            refreshPurchases()
        } else {
            startConnection()
        }
    }

    fun setDebugProPreview(enabled: Boolean) {
        if (!BuildConfig.DEBUG) return
        _state.update { it.copy(debugProPreview = enabled) }
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            _state.update { it.copy(notice = BillingNotice.BILLING_UNAVAILABLE) }
            startConnection()
            return
        }
        refreshPurchases(notifyRestore = true)
    }

    fun clearNotice() {
        _state.update { it.copy(notice = BillingNotice.NONE) }
    }

    fun launchPurchaseFlow(
        activity: Activity?,
        productId: String,
    ) {
        if (activity == null || !billingClient.isReady) {
            _state.update { it.copy(notice = BillingNotice.BILLING_UNAVAILABLE) }
            return
        }
        val details = productDetailsCache[productId]
        if (details == null) {
            _state.update { it.copy(notice = BillingNotice.BILLING_UNAVAILABLE) }
            queryCatalogAndPurchases()
            return
        }
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                _state.update { it.copy(notice = BillingNotice.BILLING_UNAVAILABLE) }
                return
            }
            productParamsBuilder.setOfferToken(offerToken)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<com.android.billingclient.api.Purchase>?,
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    scope.launch { handlePurchases(purchases, isSubType = null) }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> Unit
            else -> {
                _state.update { it.copy(notice = BillingNotice.BILLING_UNAVAILABLE) }
            }
        }
    }

    private fun queryCatalogAndPurchases() {
        querySubsDetails()
        queryInAppDetails()
        refreshPurchases()
    }

    private fun querySubsDetails() {
        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(PRODUCT_MONTHLY)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(PRODUCT_YEARLY)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                ),
            )
            .build()
        billingClient.queryProductDetailsAsync(subsParams) { result, detailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                detailsResult.productDetailsList.forEach { details ->
                    productDetailsCache[details.productId] = details
                }
                rebuildOffers()
            }
        }
    }

    private fun queryInAppDetails() {
        val inAppParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(PRODUCT_LIFETIME)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build(),
                ),
            )
            .build()
        billingClient.queryProductDetailsAsync(inAppParams) { result, detailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                detailsResult.productDetailsList.forEach { details ->
                    productDetailsCache[details.productId] = details
                }
                rebuildOffers()
            }
        }
    }

    private fun rebuildOffers() {
        val monthlyPrice = productDetailsCache[PRODUCT_MONTHLY]
            ?.subscriptionOfferDetails
            ?.firstOrNull()
            ?.pricingPhases
            ?.pricingPhaseList
            ?.firstOrNull()
            ?.formattedPrice
        val yearlyPrice = productDetailsCache[PRODUCT_YEARLY]
            ?.subscriptionOfferDetails
            ?.firstOrNull()
            ?.pricingPhases
            ?.pricingPhaseList
            ?.firstOrNull()
            ?.formattedPrice
        val lifetimePrice = productDetailsCache[PRODUCT_LIFETIME]
            ?.oneTimePurchaseOfferDetails
            ?.formattedPrice

        _state.update {
            it.copy(
                offers = listOf(
                    PlayProductOffer(PRODUCT_MONTHLY, monthlyPrice, isSubscription = true, isBestValue = false),
                    PlayProductOffer(PRODUCT_YEARLY, yearlyPrice, isSubscription = true, isBestValue = true),
                    PlayProductOffer(PRODUCT_LIFETIME, lifetimePrice, isSubscription = false, isBestValue = false),
                ),
            )
        }
    }

    private fun refreshPurchases(notifyRestore: Boolean = false) {
        val subsQuery = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        billingClient.queryPurchasesAsync(subsQuery) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                scope.launch {
                    handlePurchases(purchases, isSubType = true, notifyRestore = notifyRestore)
                }
            }
        }
        val inAppQuery = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        billingClient.queryPurchasesAsync(inAppQuery) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                scope.launch {
                    handlePurchases(purchases, isSubType = false, notifyRestore = notifyRestore)
                }
            }
        }
    }

    private fun handlePurchases(
        purchases: List<com.android.billingclient.api.Purchase>,
        isSubType: Boolean?,
        notifyRestore: Boolean = false,
    ) {
        var foundSub = false
        var foundInApp = false
        var hasPending = false

        purchases.forEach { purchase ->
            when (purchase.purchaseState) {
                com.android.billingclient.api.Purchase.PurchaseState.PENDING -> hasPending = true
                com.android.billingclient.api.Purchase.PurchaseState.PURCHASED -> {
                    acknowledgeIfNeeded(purchase)
                    if (purchase.products.any { it == PRODUCT_MONTHLY || it == PRODUCT_YEARLY }) {
                        foundSub = true
                    }
                    if (purchase.products.contains(PRODUCT_LIFETIME)) {
                        foundInApp = true
                    }
                }
            }
        }

        _state.update { current ->
            mergePurchaseState(
                current = current,
                isSubType = isSubType,
                summary = PurchaseBatchSummary(
                    foundSub = foundSub,
                    foundInApp = foundInApp,
                    hasPending = hasPending,
                    notifyRestore = notifyRestore,
                ),
            )
        }
    }

    private fun acknowledgeIfNeeded(purchase: com.android.billingclient.api.Purchase) {
        if (!purchase.isAcknowledged) {
            val ack = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            billingClient.acknowledgePurchase(ack) { }
        }
    }

    private fun mergePurchaseState(
        current: BillingUiState,
        isSubType: Boolean?,
        summary: PurchaseBatchSummary,
    ): BillingUiState {
        val nextSub = when (isSubType) {
            true -> summary.foundSub
            false -> current.hasActiveSub
            null -> current.hasActiveSub || summary.foundSub
        }
        val nextInApp = when (isSubType) {
            false -> summary.foundInApp
            true -> current.hasLifetimePurchase
            null -> current.hasLifetimePurchase || summary.foundInApp
        }
        val nextNotice = when {
            summary.hasPending -> BillingNotice.PENDING_CONFIRMATION
            summary.notifyRestore && (nextSub || nextInApp) -> BillingNotice.PURCHASE_RESTORED
            summary.foundSub || summary.foundInApp -> BillingNotice.NONE
            else -> current.notice
        }
        return current.copy(
            hasActiveSub = nextSub,
            hasLifetimePurchase = nextInApp,
            notice = nextNotice,
        )
    }
}

private data class PurchaseBatchSummary(
    val foundSub: Boolean,
    val foundInApp: Boolean,
    val hasPending: Boolean,
    val notifyRestore: Boolean,
)

data class PlayProductOffer(
    val productId: String,
    val formattedPrice: String?,
    val isSubscription: Boolean,
    val isBestValue: Boolean = false,
)

enum class BillingNotice {
    NONE,
    PENDING_CONFIRMATION,
    BILLING_UNAVAILABLE,
    PURCHASE_RESTORED,
}

data class BillingUiState(
    val isConnected: Boolean = false,
    val hasActiveSub: Boolean = false,
    val hasLifetimePurchase: Boolean = false,
    val debugProPreview: Boolean = false,
    val offers: List<PlayProductOffer> = defaultOffers(),
    val notice: BillingNotice = BillingNotice.NONE,
) {
    val isProUnlocked: Boolean
        get() = hasActiveSub || hasLifetimePurchase || debugProPreview

    val effectiveTier: AppTier
        get() = if (isProUnlocked) AppTier.PRO else AppTier.FREE

    companion object {
        fun defaultOffers(): List<PlayProductOffer> =
            listOf(
                PlayProductOffer(
                    productId = PRODUCT_MONTHLY,
                    formattedPrice = null,
                    isSubscription = true,
                    isBestValue = false,
                ),
                PlayProductOffer(
                    productId = PRODUCT_YEARLY,
                    formattedPrice = null,
                    isSubscription = true,
                    isBestValue = true,
                ),
                PlayProductOffer(
                    productId = PRODUCT_LIFETIME,
                    formattedPrice = null,
                    isSubscription = false,
                    isBestValue = false,
                ),
            )
    }
}

const val PRODUCT_MONTHLY = "cantorpitch_pro_monthly"
const val PRODUCT_YEARLY = "cantorpitch_pro_yearly"
const val PRODUCT_LIFETIME = "cantorpitch_pro_lifetime"

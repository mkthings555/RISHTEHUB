package com.example.data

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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class PlayBillingStatus {
    CONNECTING,
    READY,
    PRODUCTS_NOT_CREATED,
    UNAVAILABLE
}

sealed interface PlayBillingEvent {
    data class Purchased(
        val plan: PlanCode,
        val orderId: String,
        val isRestore: Boolean = false
    ) : PlayBillingEvent

    data class Pending(val plan: PlanCode) : PlayBillingEvent
    data object Cancelled : PlayBillingEvent
    data class Info(val message: String) : PlayBillingEvent
    data class Error(val message: String) : PlayBillingEvent
}

/**
 * Manages official Google Play Billing subscriptions (Billing Library 8.3.0).
 *
 * Play Console subscription IDs to create under Monetize -> Subscriptions:
 * - rishtehub_intro_59   (First Month Introductory)
 * - rishtehub_monthly_129 (Monthly Heritage Plan)
 * - rishtehub_yearly_999 (Annual Royal Plan)
 *
 * Supports UPI, GPay, PhonePe, Cards, NetBanking, and Play Balance natively in India.
 * No API keys or secrets are stored inside the APK.
 */
class PlayBillingManager(context: Context) : PurchasesUpdatedListener {

    private val appContext = context.applicationContext

    private val _status = MutableStateFlow(PlayBillingStatus.CONNECTING)
    val status: StateFlow<PlayBillingStatus> = _status.asStateFlow()

    private val _formattedPrices = MutableStateFlow<Map<PlanCode, String>>(emptyMap())
    val formattedPrices: StateFlow<Map<PlanCode, String>> = _formattedPrices.asStateFlow()

    private val _event = MutableStateFlow<PlayBillingEvent?>(null)
    val event: StateFlow<PlayBillingEvent?> = _event.asStateFlow()

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()
    private var pendingPlan: PlanCode? = null

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .enableAutoServiceReconnection()
        .build()

    fun start() {
        if (billingClient.isReady) {
            querySubscriptions()
            return
        }
        _status.value = PlayBillingStatus.CONNECTING
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    querySubscriptions()
                } else {
                    _status.value = PlayBillingStatus.UNAVAILABLE
                }
            }

            override fun onBillingServiceDisconnected() {
                if (_status.value != PlayBillingStatus.READY) {
                    _status.value = PlayBillingStatus.UNAVAILABLE
                }
            }
        })
    }

    fun endConnection() {
        pendingPlan = null
        if (billingClient.isReady) {
            runCatching { billingClient.endConnection() }
        }
    }

    fun consumeEvent() {
        _event.value = null
    }

    fun isPlanReady(plan: PlanCode): Boolean {
        val pid = plan.playProductId ?: return false
        return productDetailsMap.containsKey(pid) &&
            !productDetailsMap[pid]?.subscriptionOfferDetails.isNullOrEmpty()
    }

    fun querySubscriptions() {
        val subPlans = PlanCode.entries.filter { it.playProductId != null }
        val productList = subPlans.map { plan ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(plan.playProductId!!)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, queryProductDetailsResult ->
            if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
                _status.value = PlayBillingStatus.UNAVAILABLE
                return@queryProductDetailsAsync
            }

            val list = queryProductDetailsResult.productDetailsList
            productDetailsMap.clear()
            val priceUpdates = mutableMapOf<PlanCode, String>()

            list.forEach { details ->
                productDetailsMap[details.productId] = details
                val plan = PlanCode.fromPlayProductId(details.productId) ?: return@forEach
                val offer = pickBestOffer(details)
                val formatted = offer?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice
                if (!formatted.isNullOrBlank()) {
                    priceUpdates[plan] = formatted
                }
            }

            _formattedPrices.value = priceUpdates
            _status.value = if (productDetailsMap.isNotEmpty()) {
                PlayBillingStatus.READY
            } else {
                PlayBillingStatus.PRODUCTS_NOT_CREATED
            }

            // Quietly check for already-owned active subscriptions (e.g., reinstall or new phone)
            queryActivePurchases(userInitiated = false)
        }
    }

    fun launchSubscription(activity: Activity, plan: PlanCode): Result<Unit> {
        val productId = plan.playProductId
            ?: return Result.failure(IllegalArgumentException("This plan does not require a subscription."))

        if (!billingClient.isReady) {
            start()
            return Result.failure(IllegalStateException("Connecting to Google Play Billing. Please try again in a second."))
        }

        val details = productDetailsMap[productId]
            ?: return Result.failure(
                IllegalStateException("Subscription '$productId' is not live in Google Play Console yet.")
            )

        val offer = pickBestOffer(details)
            ?: return Result.failure(
                IllegalStateException("No active base plan offer found for '$productId' in Play Console.")
            )

        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .setOfferToken(offer.offerToken)
            .build()

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
            .build()

        pendingPlan = plan
        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            pendingPlan = null
            return Result.failure(
                IllegalStateException(
                    result.debugMessage.ifBlank { "Could not open Google Play checkout." }
                )
            )
        }
        return Result.success(Unit)
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            start()
            _event.value = PlayBillingEvent.Info("Connecting to Google Play… tap Restore again in a moment.")
            return
        }
        queryActivePurchases(userInitiated = true)
    }

    private fun queryActivePurchases(userInitiated: Boolean) {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()

        billingClient.queryPurchasesAsync(params) { billingResult, purchases ->
            if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
                if (userInitiated) {
                    _event.value = PlayBillingEvent.Error("Could not check Google Play subscriptions right now.")
                }
                return@queryPurchasesAsync
            }

            val activePurchases = purchases.filter {
                it.purchaseState == Purchase.PurchaseState.PURCHASED
            }
            if (activePurchases.isEmpty()) {
                if (userInitiated) {
                    _event.value = PlayBillingEvent.Info("No active Google Play subscription found for this Google account.")
                }
                return@queryPurchasesAsync
            }

            // Pick the highest-tier active subscription if multiple exist
            val best = activePurchases.maxByOrNull { purchase ->
                val plan = purchase.products.firstNotNullOfOrNull { PlanCode.fromPlayProductId(it) }
                when (plan) {
                    PlanCode.YEARLY_999 -> 3
                    PlanCode.STANDARD_129 -> 2
                    PlanCode.FIRST_MONTH_59 -> 1
                    else -> 0
                }
            } ?: return@queryPurchasesAsync

            processPurchasedItem(best, isRestore = true)
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: List<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases.isNullOrEmpty()) {
                    pendingPlan = null
                    return
                }
                purchases.forEach { purchase ->
                    when (purchase.purchaseState) {
                        Purchase.PurchaseState.PURCHASED -> processPurchasedItem(purchase, isRestore = false)
                        Purchase.PurchaseState.PENDING -> {
                            val plan = purchase.products.firstNotNullOfOrNull { PlanCode.fromPlayProductId(it) }
                                ?: pendingPlan
                                ?: PlanCode.STANDARD_129
                            pendingPlan = null
                            _event.value = PlayBillingEvent.Pending(plan)
                        }
                        else -> Unit
                    }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                pendingPlan = null
                _event.value = PlayBillingEvent.Cancelled
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                pendingPlan = null
                _event.value = PlayBillingEvent.Info("You already own this plan — restoring your subscription.")
                queryActivePurchases(userInitiated = true)
            }
            BillingClient.BillingResponseCode.NETWORK_ERROR -> {
                pendingPlan = null
                _event.value = PlayBillingEvent.Error("Network issue with Google Play. Please check your internet and try again.")
            }
            BillingClient.BillingResponseCode.BILLING_UNAVAILABLE -> {
                pendingPlan = null
                _event.value = PlayBillingEvent.Error("Google Play Billing is unavailable on this device right now.")
            }
            else -> {
                pendingPlan = null
                val msg = billingResult.debugMessage.ifBlank { "Google Play purchase could not be completed." }
                _event.value = PlayBillingEvent.Error(msg)
            }
        }
    }

    private fun processPurchasedItem(purchase: Purchase, isRestore: Boolean) {
        val plan = purchase.products.firstNotNullOfOrNull { PlanCode.fromPlayProductId(it) }
            ?: pendingPlan
            ?: return
        pendingPlan = null
        val orderId = purchase.orderId?.takeIf { it.isNotBlank() } ?: "GPA.ACTIVE"

        if (purchase.isAcknowledged) {
            _event.value = PlayBillingEvent.Purchased(plan = plan, orderId = orderId, isRestore = isRestore)
            return
        }

        val ackParams = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()

        billingClient.acknowledgePurchase(ackParams) { ackResult ->
            if (ackResult.responseCode == BillingClient.BillingResponseCode.OK) {
                _event.value = PlayBillingEvent.Purchased(plan = plan, orderId = orderId, isRestore = isRestore)
            } else {
                _event.value = PlayBillingEvent.Error(
                    "Payment received, awaiting confirmation. Please tap Restore Purchases shortly."
                )
            }
        }
    }

    private fun pickBestOffer(details: ProductDetails): ProductDetails.SubscriptionOfferDetails? {
        val offers = details.subscriptionOfferDetails ?: return null
        // Prefer an introductory/offerId offer if configured in Play Console; otherwise take the base plan offer
        return offers.firstOrNull { !it.offerId.isNullOrBlank() } ?: offers.firstOrNull()
    }
}

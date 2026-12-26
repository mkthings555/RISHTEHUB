package com.example.data

import android.app.Activity
import com.example.BuildConfig
import com.razorpay.Checkout
import com.razorpay.PaymentData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

enum class RazorpayMode {
    NOT_CONFIGURED,
    TEST,
    LIVE
}

sealed interface RazorpayEvent {
    data class Success(
        val plan: PlanCode,
        val paymentId: String,
        val isTestMode: Boolean
    ) : RazorpayEvent

    data class Cancelled(val plan: PlanCode) : RazorpayEvent
    data class Failed(val message: String) : RazorpayEvent
}

/**
 * Isolates Razorpay Checkout SDK setup, key validation, and result bridging
 * between ComponentActivity (PaymentResultWithDataListener) and Compose state.
 *
 * Security note: Only the publishable Key ID (rzp_test_ / rzp_live_) is read
 * from BuildConfig via the Secrets Gradle Plugin. The Key Secret must NEVER be
 * embedded in the Android app — server-side Order creation and HMAC signature
 * verification are required before accepting real production funds.
 */
object RazorpayHelper {

    private const val BRAND_COLOR_HEX = "#51061A"
    private const val CURRENCY_INR = "INR"

    private var pendingPlan: PlanCode? = null

    private val _lastEvent = MutableStateFlow<RazorpayEvent?>(null)
    val lastEvent: StateFlow<RazorpayEvent?> = _lastEvent.asStateFlow()

    private fun rawKeyId(): String = BuildConfig.RAZORPAY_KEY_ID.trim()

    fun currentMode(): RazorpayMode {
        val key = rawKeyId()
        if (key.isEmpty() || key.contains("DEFAULT_VALUE", ignoreCase = true) || key.length < 14) {
            return RazorpayMode.NOT_CONFIGURED
        }
        return when {
            key.startsWith("rzp_live_") -> RazorpayMode.LIVE
            key.startsWith("rzp_test_") -> RazorpayMode.TEST
            else -> RazorpayMode.NOT_CONFIGURED
        }
    }

    fun isConfigured(): Boolean = currentMode() != RazorpayMode.NOT_CONFIGURED

    fun isTestMode(): Boolean = currentMode() == RazorpayMode.TEST

    fun consumeEvent() {
        _lastEvent.value = null
    }

    fun clearPendingSession() {
        pendingPlan = null
    }

    fun startCheckout(
        activity: Activity,
        plan: PlanCode,
        userId: String,
        userName: String,
        userEmail: String,
        userPhone: String
    ): Result<Unit> {
        val mode = currentMode()
        if (mode == RazorpayMode.NOT_CONFIGURED) {
            return Result.failure(
                IllegalStateException("Razorpay Key ID is not configured yet. Add RAZORPAY_KEY_ID in AI Studio Secrets.")
            )
        }
        if (plan.amountInPaise <= 0L) {
            return Result.failure(
                IllegalArgumentException("This plan does not require a Razorpay payment.")
            )
        }

        return try {
            val checkout = Checkout()
            checkout.setKeyID(rawKeyId())

            val cleanEmail = userEmail.trim().take(120)
            val cleanPhone = userPhone.filter { it.isDigit() || it == '+' }.take(15)
            val cleanName = userName.trim().ifEmpty { "RishteHub Member" }.take(60)

            val prefill = JSONObject().apply {
                if (cleanEmail.isNotEmpty()) put("email", cleanEmail)
                if (cleanPhone.length >= 10) put("contact", cleanPhone)
                put("name", cleanName)
            }

            val notes = JSONObject().apply {
                put("app", "RishteHub")
                put("plan_code", plan.name)
                put("user_id", userId.take(64))
                put("mode", mode.name)
            }

            val theme = JSONObject().apply {
                put("color", BRAND_COLOR_HEX)
            }

            val options = JSONObject().apply {
                put("name", "RishteHub")
                put("description", "${plan.title} (${plan.priceLabel})")
                put("currency", CURRENCY_INR)
                put("amount", plan.amountInPaise)
                put("send_sms_hash", false)
                put("prefill", prefill)
                put("notes", notes)
                put("theme", theme)
                put("retry", JSONObject().apply {
                    put("enabled", true)
                    put("max_count", 2)
                })
            }

            pendingPlan = plan
            checkout.open(activity, options)
            Result.success(Unit)
        } catch (e: Exception) {
            pendingPlan = null
            Result.failure(e)
        }
    }

    fun dispatchSuccess(razorpayPaymentId: String?, @Suppress("UNUSED_PARAMETER") paymentData: PaymentData?) {
        val plan = pendingPlan ?: return
        pendingPlan = null
        val safePaymentId = razorpayPaymentId?.trim().orEmpty().take(48)
        if (safePaymentId.isEmpty()) {
            _lastEvent.value = RazorpayEvent.Failed("Payment finished without a receipt ID. Please contact support.")
            return
        }
        _lastEvent.value = RazorpayEvent.Success(
            plan = plan,
            paymentId = safePaymentId,
            isTestMode = isTestMode()
        )
    }

    fun dispatchError(errorCode: Int, response: String?, @Suppress("UNUSED_PARAMETER") paymentData: PaymentData?) {
        val plan = pendingPlan
        pendingPlan = null
        if (errorCode == Checkout.PAYMENT_CANCELED && plan != null) {
            _lastEvent.value = RazorpayEvent.Cancelled(plan)
            return
        }
        val friendly = when (errorCode) {
            Checkout.NETWORK_ERROR -> "Network error during payment. Check your internet and try again."
            Checkout.INVALID_OPTIONS -> "Invalid Razorpay checkout configuration. Please verify your RAZORPAY_KEY_ID."
            else -> extractErrorDescription(response)
        }
        _lastEvent.value = RazorpayEvent.Failed(friendly)
    }

    private fun extractErrorDescription(response: String?): String {
        if (response.isNullOrBlank()) return "Payment could not be completed. No money was charged."
        return runCatching {
            val root = JSONObject(response)
            val errObj = root.optJSONObject("error")
            errObj?.optString("description")?.takeIf { it.isNotBlank() }?.take(120)
                ?: response.take(120)
        }.getOrElse {
            "Payment could not be completed. Please try again."
        }
    }
}

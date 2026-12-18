package com.example.domain.monetization

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class SubscriptionTier {
    FREE,
    PRO
}

enum class EntitlementFeature {
    UNLIMITED_PROJECTS,
    EXPORT_PROJECT_REPORT,
    ADVANCED_COST_HISTORY,
    FUTURE_PREMIUM_TOOLS,
    UNLIMITED_DETAILED_ESTIMATES,
    MULTIPLE_PRICE_PROFILES,
    ADVANCED_COST_COMPARISON,
    PDF_EXPORT,
    SPREADSHEET_EXPORT,
    CUSTOM_TEMPLATES
}

data class EntitlementState(
    val tier: SubscriptionTier = SubscriptionTier.FREE,
    val maxFreeProjects: Int = FREE_PROJECT_LIMIT,
    val maxFreeDetailedEstimates: Int = FREE_DETAILED_ESTIMATE_LIMIT,
    val maxFreePriceProfiles: Int = FREE_PRICE_PROFILE_LIMIT,
    val providerStatus: BillingProviderStatus = BillingProviderStatus.NOT_CONFIGURED
) {
    val isPro: Boolean
        get() = tier == SubscriptionTier.PRO

    fun hasFeature(feature: EntitlementFeature): Boolean = when (tier) {
        SubscriptionTier.PRO -> true
        SubscriptionTier.FREE -> false
    }

    fun canCreateProject(currentProjectCount: Int): Boolean {
        return isPro || currentProjectCount < maxFreeProjects
    }

    fun canCreateDetailedEstimate(currentCount: Int): Boolean {
        return isPro || currentCount < maxFreeDetailedEstimates
    }

    fun canCreatePriceProfile(currentCount: Int): Boolean {
        return isPro || currentCount < maxFreePriceProfiles
    }

    companion object {
        const val FREE_PROJECT_LIMIT = 3
        const val FREE_DETAILED_ESTIMATE_LIMIT = 2
        const val FREE_PRICE_PROFILE_LIMIT = 2
    }
}

enum class BillingProviderStatus {
    NOT_CONFIGURED,
    READY
}

/**
 * Clean monetization boundary so real billing providers (Google Play Billing, Cafe Bazaar, Myket)
 * can be plugged in later without touching calculation logic or UI screens.
 */
interface EntitlementRepository {
    fun observeEntitlement(): Flow<EntitlementState>
    suspend fun refreshEntitlement()
}

class LocalEntitlementRepository : EntitlementRepository {
    private val state = MutableStateFlow(EntitlementState())

    override fun observeEntitlement(): Flow<EntitlementState> = state.asStateFlow()

    override suspend fun refreshEntitlement() {
        // Placeholder hook for future offline-cached store license verification.
        // Intentionally leaves tier at FREE without fake purchase simulation.
    }
}

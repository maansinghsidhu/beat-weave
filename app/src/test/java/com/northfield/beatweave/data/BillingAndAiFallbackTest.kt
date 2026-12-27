package com.northfield.beatweave.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.northfield.beatweave.data.billing.BeatWeaveProductIds
import com.northfield.beatweave.data.billing.BillingUiState
import com.northfield.beatweave.data.local.DemoSeeder
import com.northfield.beatweave.data.remote.CloudSyncRepository
import com.northfield.beatweave.data.remote.ContinuityAuditorService
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BillingAndAiFallbackTest {

    @Test
    fun `billing fallback catalog exposes monthly yearly and lifetime plans`() {
        val state = BillingUiState()
        val ids = state.plans.map { it.productId }.toSet()
        assertTrue(ids.contains(BeatWeaveProductIds.PRO_MONTHLY))
        assertTrue(ids.contains(BeatWeaveProductIds.PRO_YEARLY))
        assertTrue(ids.contains(BeatWeaveProductIds.PRO_LIFETIME))
        assertFalse(state.isProPurchased)
    }

    @Test
    fun `continuity auditor falls back cleanly to offline engine when firebase unprovisioned`() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val service = ContinuityAuditorService(context)
        assertFalse(service.isCloudAiAvailable())

        val now = 1000L
        val novel = DemoSeeder.buildStarterNovel(now)
        val beats = DemoSeeder.buildStarterBeats(novel.id, now)
        val chars = DemoSeeder.buildStarterCharacters(novel.id, now)
        val edges = DemoSeeder.buildStarterEdges(novel.id, now)

        val report = service.auditNovelContinuity(novel, beats, chars, edges)
        assertEquals("offline-engine", report.source)
        assertTrue(report.overallScore in 1..100)
        assertTrue(report.findings.isNotEmpty())
    }

    @Test
    fun `cloud sync repository degrades safely without google services json`() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val syncRepo = CloudSyncRepository(context)
        assertFalse(syncRepo.accountState.value.isFirebaseConfigured)
        assertFalse(syncRepo.accountState.value.isSignedIn)

        val result = syncRepo.pushWorkspaceSnapshot(
            novels = emptyList(),
            beats = emptyList(),
            characters = emptyList(),
            edges = emptyList(),
            sprints = emptyList(),
            useDynamicColor = false,
        )
        assertTrue(result.isFailure)
    }
}

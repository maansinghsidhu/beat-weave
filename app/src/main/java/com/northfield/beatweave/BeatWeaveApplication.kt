package com.northfield.beatweave

import android.app.Application
import com.northfield.beatweave.data.BeatWeaveRepository
import com.northfield.beatweave.data.billing.PlayBillingManager
import com.northfield.beatweave.data.export.AndroidDocumentExporter
import com.northfield.beatweave.data.local.BeatWeaveDatabase
import com.northfield.beatweave.data.local.BeatWeavePreferences
import com.northfield.beatweave.data.remote.CloudSyncRepository
import com.northfield.beatweave.data.remote.ContinuityAuditorService
import com.northfield.beatweave.widget.BeatWeaveSprintWidget

class BeatWeaveApplication : Application() {

    val repository: BeatWeaveRepository by lazy {
        val db = BeatWeaveDatabase.getInstance(this)
        val prefs = BeatWeavePreferences(this)
        val billing = PlayBillingManager(this)
        val auditor = ContinuityAuditorService(this)
        val cloudSync = CloudSyncRepository(this)
        BeatWeaveRepository(
            context = this,
            dao = db.beatWeaveDao(),
            preferences = prefs,
            billingGateway = billing,
            continuityAuditor = auditor,
            cloudSync = cloudSync,
            onWidgetRefreshRequested = {
                BeatWeaveSprintWidget.refreshAll(this)
            },
        )
    }

    val exporter: AndroidDocumentExporter by lazy {
        AndroidDocumentExporter(this)
    }
}

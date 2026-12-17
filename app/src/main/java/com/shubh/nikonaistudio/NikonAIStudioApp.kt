package com.shubh.nikonaistudio

import android.app.Application
import android.content.Context
import com.shubh.nikonaistudio.data.DiagnosticsLogger
import com.shubh.nikonaistudio.data.JpegEncoderCheck
import com.shubh.nikonaistudio.data.PhotoStorage
import com.shubh.nikonaistudio.data.SessionRepository
import com.shubh.nikonaistudio.data.db.StudioDatabase
import com.shubh.nikonaistudio.imaging.JpegExporter
import com.shubh.nikonaistudio.imaging.PhotoDecoder

/**
 * Manual dependency container. Phase 1 is deliberately small: one Room
 * database, one storage helper, one decoder and one exporter. There is no DI
 * framework, no network client and no background service yet.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val logger = DiagnosticsLogger(appContext)
    val photoStorage = PhotoStorage(appContext)
    val photoDecoder = PhotoDecoder()
    val jpegEncoderCheck = JpegEncoderCheck(appContext)

    private val database = StudioDatabase.create(appContext)
    val sessionRepository = SessionRepository(database.photoSessionDao(), photoStorage)
    val jpegExporter = JpegExporter(appContext, logger, photoDecoder)

    init {
        logger.log(
            "APP",
            "started version=${BuildConfig.VERSION_NAME} code=${BuildConfig.VERSION_CODE}",
        )
    }
}

class NikonAIStudioApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

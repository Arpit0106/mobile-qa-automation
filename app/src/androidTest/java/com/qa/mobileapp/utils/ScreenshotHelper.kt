package com.qa.mobileapp.utils

import android.content.Context
import android.os.Environment
import android.util.Log
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Captures screenshots via UI Automator [UiDevice] and integrates with JUnit's
 * [TestWatcher] lifecycle to automatically save failure evidence.
 *
 * Screenshots are saved inside the app's external Pictures directory so no
 * runtime storage permission prompt is triggered on Android 10–15 devices, and
 * Firebase Test Lab can pull them cleanly using `--directories-to-pull`.
 */
object ScreenshotHelper {

    private const val TAG = "QA_ScreenshotHelper"
    private const val SCREENSHOT_SUBDIR = "qa_screenshots"

    fun capture(context: Context, filePrefix: String): File? {
        return try {
            val instrumentation = InstrumentationRegistry.getInstrumentation()
            val device = UiDevice.getInstance(instrumentation)
            val baseDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
                ?: context.filesDir
            val screenshotDir = File(baseDir, SCREENSHOT_SUBDIR).apply { mkdirs() }

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(Date())
            val sanitizedPrefix = filePrefix.replace(Regex("[^A-Za-z0-9_.-]"), "_")
            val outputFile = File(screenshotDir, "${sanitizedPrefix}_${timestamp}.png")

            val captured = device.takeScreenshot(outputFile)
            if (captured) {
                Log.i(TAG, "Screenshot saved: ${outputFile.absolutePath}")
                outputFile
            } else {
                Log.w(TAG, "UiDevice.takeScreenshot returned false for $sanitizedPrefix")
                null
            }
        } catch (ex: Exception) {
            Log.e(TAG, "Failed to capture screenshot: ${ex.message}", ex)
            null
        }
    }
}

/**
 * JUnit [TestWatcher] rule that automatically records a failure screenshot
 * and logs test lifecycle transitions to Logcat for cloud debugging.
 */
class FailureScreenshotRule : TestWatcher() {

    private val tag = "QA_TestRunner"

    override fun starting(description: Description) {
        Log.i(tag, "START TEST: ${description.className}#${description.methodName}")
    }

    override fun succeeded(description: Description) {
        Log.i(tag, "PASS TEST: ${description.className}#${description.methodName}")
    }

    override fun failed(e: Throwable, description: Description) {
        Log.e(
            tag,
            "FAIL TEST: ${description.className}#${description.methodName} - ${e.message}",
            e
        )
        val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
        ScreenshotHelper.capture(
            context = targetContext,
            filePrefix = "FAIL_${description.methodName}"
        )
    }
}

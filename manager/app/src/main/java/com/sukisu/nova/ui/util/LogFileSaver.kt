package com.sukisu.nova.ui.util

import android.content.Context
import android.os.Build
import android.os.Environment
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Saves a log file into the public Downloads collection and returns its location for display.
 *
 * Android 10+ requires MediaStore here; direct file writes into public storage fail under
 * scoped storage and leave the user with a "Failed to save log" error.
 */
internal fun saveLogToDownloads(
    context: Context,
    fileNamePrefix: String,
    content: String,
): String {
    val format = SimpleDateFormat("yyyy-MM-dd-HH-mm-ss", Locale.getDefault())
    val fileName = "${fileNamePrefix}_${format.format(Date())}.log"

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val destination = DownloadDestination.create(context, fileName, "text/plain")
        try {
            destination.openOutputStream().bufferedWriter(Charsets.UTF_8).use { writer ->
                writer.write(content)
            }
            destination.publish()
        } catch (e: Throwable) {
            destination.delete()
            throw e
        }
        return "${Environment.DIRECTORY_DOWNLOADS}/${destination.displayName}"
    }

    @Suppress("DEPRECATION")
    val directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
    if (!directory.isDirectory && !directory.mkdirs()) {
        throw IOException("Cannot create Downloads directory")
    }
    val file = File(directory, fileName)
    try {
        file.writeText(content)
    } catch (e: Throwable) {
        file.delete()
        throw e
    }
    return file.absolutePath
}

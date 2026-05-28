package com.novaday.app.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

object MediaHelper {

    /**
     * Copie un média (photo ou fichier) dans le dossier privé de l'app.
     * Retourne le chemin absolu du fichier copié, ou null en cas d'erreur.
     */
    fun copyToPrivateStorage(context: Context, uri: Uri, subDir: String = "medias"): String? {
        return try {
            val dir = File(context.filesDir, subDir).also { it.mkdirs() }
            val ext = context.contentResolver
                .getType(uri)
                ?.substringAfterLast("/")
                ?.let { ".$it" } ?: ""
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val destFile  = File(dir, "NOVA_${timestamp}$ext")

            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output -> input.copyTo(output) }
            }
            destFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun deleteFile(path: String) {
        try { File(path).delete() } catch (_: Exception) {}
    }

    fun getFileName(path: String): String = File(path).name
}
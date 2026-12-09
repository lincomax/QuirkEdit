/*
 * Copyright Squircle CE contributors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.blacksquircle.ui.feature.editor.ui.editor.compose

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.blacksquircle.ui.feature.editor.domain.model.DocumentModel
import com.blacksquircle.ui.feature.editor.ui.editor.model.DocumentState
import timber.log.Timber
import java.io.File

private const val MAX_TEXT_EXTRA = 100_000

/** Opened files share as files, new tabs that were never saved share as text */
internal fun Context.shareDocument(state: DocumentState) {
    val document = state.document
    val text = state.content?.toString()
    try {
        val intent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_SUBJECT, document.displayName)
        }
        if (document.isUntitled && text != null && text.length <= MAX_TEXT_EXTRA) {
            intent.type = "text/plain"
            intent.putExtra(Intent.EXTRA_TEXT, text)
        } else {
            val file = shareFile(document, text) ?: return
            val uri = FileProvider.getUriForFile(this, "$packageName.provider", file)
            val type = contentResolver.getType(uri)
            /** Unknown extensions come back as binary, but everything here is text */
            intent.type = if (type == null || type == "application/octet-stream") "text/plain" else type
            intent.putExtra(Intent.EXTRA_STREAM, uri)
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(intent, document.displayName))
    } catch (e: Exception) {
        Timber.e(e, e.message)
    }
}

/** The original when it can be sent as it is, otherwise a copy with the same name */
private fun Context.shareFile(document: DocumentModel, text: String?): File? {
    val original = File(document.path)
    if (document.scheme == "file" && original.isFile && (!document.modified || text == null)) {
        return original
    }

    /** Only the newest copy is kept */
    val folder = File(cacheDir, "share").apply {
        deleteRecursively()
        mkdirs()
    }
    val name = document.displayName.replace('/', '_').ifBlank { "untitled" }
    val copy = folder.resolve(if (document.isUntitled && '.' !in name) "$name.txt" else name)

    /** Unchanged files keep their exact bytes, otherwise what's on screen is sent */
    val copied = !document.modified && document.scheme == "content" && try {
        contentResolver.openInputStream(Uri.parse(document.fileUri))?.use { source ->
            copy.outputStream().use { source.copyTo(it) }
        } != null
    } catch (e: Exception) {
        Timber.e(e, e.message)
        false
    }
    if (!copied) {
        copy.writeText(text ?: return null)
    }
    return copy
}

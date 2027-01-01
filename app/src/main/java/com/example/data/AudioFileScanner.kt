package com.example.data

import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import com.example.R
import com.example.model.MusicTrack
import com.example.model.Playlist
import com.example.model.TrackAccentStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

object AudioFileScanner {

    val SUPPORTED_FORMATS = listOf(
        "MP3", "FLAC", "WAV", "M4A", "AAC", "OGG",
        "OPUS", "WMA", "AIFF", "AMR", "ALAC", "3GP",
        "WEBM", "MKA", "MIDI"
    )

    private val AUDIO_EXTENSIONS = setOf(
        "mp3", "flac", "wav", "m4a", "aac", "ogg",
        "opus", "wma", "aiff", "aif", "amr", "alac", "3gp",
        "webm", "mka", "mid", "midi"
    )

    fun getBundledTracks(context: Context): List<MusicTrack> {
        val now = System.currentTimeMillis()
        val pkg = context.packageName
        return listOf(
            MusicTrack(
                id = "bundled_brisa_no_jardim",
                title = "Brisa no Jardim",
                artist = "Estúdio Sálvia",
                album = "Manhãs Translúcidas",
                durationMs = 12630L,
                formatBadge = "WAV",
                sizeLabel = "544 KB",
                sourceLabel = "Biblioteca Brisa",
                uriString = "android.resource://$pkg/${R.raw.brisa_no_jardim}",
                rawResId = R.raw.brisa_no_jardim,
                accentStyle = TrackAccentStyle.GREEN,
                isFavorite = true,
                lastPlayedAt = now - 300_000L
            ),
            MusicTrack(
                id = "bundled_tarde_pessego",
                title = "Tarde Pêssego",
                artist = "Duo Horizonte",
                album = "Cores Quentes",
                durationMs = 13330L,
                formatBadge = "WAV",
                sizeLabel = "574 KB",
                sourceLabel = "Biblioteca Brisa",
                uriString = "android.resource://$pkg/${R.raw.tarde_pessego}",
                rawResId = R.raw.tarde_pessego,
                accentStyle = TrackAccentStyle.ORANGE,
                isFavorite = true,
                lastPlayedAt = now - 900_000L
            ),
            MusicTrack(
                id = "bundled_manha_serena",
                title = "Manhã Serena",
                artist = "Clara & Acústico",
                album = "Folhas de Primavera",
                durationMs = 11430L,
                formatBadge = "WAV",
                sizeLabel = "492 KB",
                sourceLabel = "Biblioteca Brisa",
                uriString = "android.resource://$pkg/${R.raw.manha_serena}",
                rawResId = R.raw.manha_serena,
                accentStyle = TrackAccentStyle.GREEN,
                isFavorite = false,
                lastPlayedAt = 0L
            ),
            MusicTrack(
                id = "bundled_luz_ambar",
                title = "Luz Âmbar",
                artist = "Lo-Fi Tropical",
                album = "Sessão Noturna",
                durationMs = 14120L,
                formatBadge = "WAV",
                sizeLabel = "608 KB",
                sourceLabel = "Biblioteca Brisa",
                uriString = "android.resource://$pkg/${R.raw.luz_ambar}",
                rawResId = R.raw.luz_ambar,
                accentStyle = TrackAccentStyle.ORANGE,
                isFavorite = false,
                lastPlayedAt = 0L
            )
        )
    }

    fun getDefaultPlaylists(): List<Playlist> = listOf(
        Playlist(
            id = "pl_favoritas",
            name = "Favoritas da Brisa",
            description = "Suas faixas marcadas com coração",
            trackIds = listOf("bundled_brisa_no_jardim", "bundled_tarde_pessego"),
            isOrange = false
        ),
        Playlist(
            id = "pl_relax",
            name = "Foco & Pêssego",
            description = "Seleção acústica suave para se concentrar",
            trackIds = listOf(
                "bundled_brisa_no_jardim",
                "bundled_tarde_pessego",
                "bundled_manha_serena",
                "bundled_luz_ambar"
            ),
            isOrange = true
        )
    )

    fun resolveBundledRawResId(trackId: String): Int? = when (trackId) {
        "bundled_brisa_no_jardim" -> R.raw.brisa_no_jardim
        "bundled_tarde_pessego" -> R.raw.tarde_pessego
        "bundled_manha_serena" -> R.raw.manha_serena
        "bundled_luz_ambar" -> R.raw.luz_ambar
        else -> null
    }

    suspend fun importAudioUris(
        context: Context,
        uris: List<Uri>,
        sourceLabel: String
    ): List<MusicTrack> = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        uris.mapIndexedNotNull { index, uri ->
            try {
                resolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Some document providers do not grant persistable permissions; still readable in session.
            } catch (_: UnsupportedOperationException) {
            }
            extractTrackFromUri(context, resolver, uri, sourceLabel, index)
        }
    }

    suspend fun scanFolderTree(
        context: Context,
        treeUri: Uri
    ): List<MusicTrack> = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        try {
            resolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) {
        }

        val rootDocId = DocumentsContract.getTreeDocumentId(treeUri)
        val audioUris = mutableListOf<Uri>()
        collectAudioDocuments(resolver, treeUri, rootDocId, audioUris, depth = 0)

        audioUris.mapIndexedNotNull { index, docUri ->
            extractTrackFromUri(context, resolver, docUri, "Pasta local", index)
        }
    }

    private fun collectAudioDocuments(
        resolver: ContentResolver,
        treeUri: Uri,
        parentDocId: String,
        out: MutableList<Uri>,
        depth: Int
    ) {
        if (depth > 3 || out.size >= 120) return
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE
        )
        try {
            resolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                val idCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)

                while (cursor.moveToNext() && out.size < 120) {
                    val docId = if (idCol >= 0) cursor.getString(idCol) else continue
                    val name = if (nameCol >= 0) cursor.getString(nameCol) ?: "" else ""
                    val mime = if (mimeCol >= 0) cursor.getString(mimeCol) ?: "" else ""

                    if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                        collectAudioDocuments(resolver, treeUri, docId, out, depth + 1)
                    } else if (isAudioFile(name, mime)) {
                        out.add(DocumentsContract.buildDocumentUriUsingTree(treeUri, docId))
                    }
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun isAudioFile(name: String, mime: String): Boolean {
        if (mime.startsWith("audio/") || mime == "application/ogg" ||
            mime == "application/midi" || mime == "application/x-midi"
        ) {
            return true
        }
        val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
        return ext in AUDIO_EXTENSIONS
    }

    private fun extractTrackFromUri(
        context: Context,
        resolver: ContentResolver,
        uri: Uri,
        sourceLabel: String,
        index: Int
    ): MusicTrack? {
        var displayName = "Faixa de áudio"
        var sizeBytes = 0L

        try {
            resolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) displayName = cursor.getString(nameIdx) ?: displayName
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) sizeBytes = cursor.getLong(sizeIdx)
                }
            }
        } catch (_: Exception) {
        }

        val retriever = MediaMetadataRetriever()
        var metaTitle: String? = null
        var metaArtist: String? = null
        var metaAlbum: String? = null
        var metaDuration = 0L

        try {
            retriever.setDataSource(context, uri)
            metaTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
            metaArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                ?: retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST)
            metaAlbum = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
            metaDuration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
        } catch (_: Exception) {
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }

        val ext = displayName.substringAfterLast('.', "")
            .uppercase(Locale.ROOT)
            .takeIf { it.isNotBlank() && it.length <= 5 }
            ?: resolver.getType(uri)?.substringAfterLast('/')?.uppercase(Locale.ROOT)?.take(4)
            ?: "ÁUDIO"

        val cleanTitle = metaTitle?.takeIf { it.isNotBlank() }
            ?: displayName.substringBeforeLast('.').ifBlank { displayName }

        val stableUriId = UUID.nameUUIDFromBytes(
            uri.toString().toByteArray(Charsets.UTF_8)
        ).toString().take(12)
        return MusicTrack(
            id = "uri_$stableUriId",
            title = cleanTitle,
            artist = metaArtist?.takeIf { it.isNotBlank() } ?: "Artista desconhecido",
            album = metaAlbum?.takeIf { it.isNotBlank() } ?: sourceLabel,
            durationMs = metaDuration,
            formatBadge = ext,
            sizeLabel = formatFileSize(sizeBytes),
            sourceLabel = sourceLabel,
            uriString = uri.toString(),
            rawResId = null,
            accentStyle = if (index % 2 == 0) TrackAccentStyle.GREEN else TrackAccentStyle.ORANGE,
            isFavorite = false,
            lastPlayedAt = System.currentTimeMillis()
        )
    }

    suspend fun extractAlbumArt(context: Context, track: MusicTrack): Bitmap? = withContext(Dispatchers.IO) {
        if (track.rawResId != null) return@withContext null
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, Uri.parse(track.uriString))
            val bytes = retriever.embeddedPicture ?: return@withContext null
            val boundsOptions = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, boundsOptions)
            val maxDim = maxOf(boundsOptions.outWidth, boundsOptions.outHeight)
            var sampleSize = 1
            while (maxDim / sampleSize > 720) {
                sampleSize *= 2
            }
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOptions)
        } catch (_: Exception) {
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "Áudio local"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return "${kb.roundToInt()} KB"
        val mb = kb / 1024.0
        return String.format(Locale.forLanguageTag("pt-BR"), "%.1f MB", mb)
    }

    fun formatDuration(ms: Long): String {
        if (ms <= 0L) return "0:00"
        val totalSeconds = (ms / 1000L).toInt()
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%d:%02d", minutes, seconds)
        }
    }
}

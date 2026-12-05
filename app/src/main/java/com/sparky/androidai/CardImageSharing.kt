package com.sparky.androidai

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private const val SHARED_FOLDER_NAME = "shared" //No I18N
private const val CARD_FILE_NAME = "shared_card.png" //No I18N
private const val FILE_PROVIDER_SUFFIX = ".fileprovider" //No I18N
private const val PNG_MIME_TYPE = "image/png" //No I18N
private const val PNG_QUALITY = 100

suspend fun shareCardImage(context: Context, cardImage: Bitmap, chooserTitle: String) {
    val imageFile = withContext(Dispatchers.IO) {
        val sharedFolder = File(context.cacheDir, SHARED_FOLDER_NAME).apply { mkdirs() }
        File(sharedFolder, CARD_FILE_NAME).also { file ->
            file.outputStream().use { output ->
                cardImage.copy(Bitmap.Config.ARGB_8888, false)
                    .compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, output)
            }
        }
    }
    val imageUri = FileProvider.getUriForFile(context, context.packageName + FILE_PROVIDER_SUFFIX, imageFile)
    val shareIntent = Intent(Intent.ACTION_SEND)
        .setType(PNG_MIME_TYPE)
        .putExtra(Intent.EXTRA_STREAM, imageUri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    context.startActivity(Intent.createChooser(shareIntent, chooserTitle))
}

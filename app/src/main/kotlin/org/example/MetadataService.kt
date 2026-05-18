package org.example

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardOpenOption

class MetadataService(private val context: Context) {

    private val nefFileHandler = NefFileHandler()

    fun processFile(file: File): Map<String, Any> {
        val metadataMap = mutableMapOf<String, Any>()

        // Read NEF file metadata
        val nefMetadata = nefFileHandler.readNefFile(file)
        metadataMap.putAll(nefMetadata)

        // Check for XMP sidecar file and read its contents
        val xmpFilePath = "${file.parent}/${file.nameWithoutExtension}.xmp"
        if (File(xmpFilePath).exists()) {
            val xmpMetadata = nefFileHandler.readXmpFile(xmpFilePath)
            metadataMap.putAll(xmpMetadata)
        }

        return metadataMap
    }

    fun updateStarRating(file: File, stars: Int) {
        val xmpFilePath = "${file.parent}/${file.nameWithoutExtension}.xmp"
        if (!File(xmpFilePath).exists()) {
            throw IllegalArgumentException("XMP file does not exist")
        }

        // Read existing content
        val content = Files.readAllLines(File(xmpFilePath).toPath()).joinToString("\n")

        // Update star rating
        val updatedContent = content.replace(Regex("stars:\\d+"), "stars:$stars")

        // Write back to the XMP file
        Files.write(File(xmpFilePath).toPath(), updatedContent.toByteArray(), StandardOpenOption.TRUNCATE_EXISTING)
    }

    fun markAsRejected(file: File, isRejected: Boolean) {
        val xmpFilePath = "${file.parent}/${file.nameWithoutExtension}.xmp"
        if (!File(xmpFilePath).exists()) {
            throw IllegalArgumentException("XMP file does not exist")
        }

        // Read existing content
        val content = Files.readAllLines(File(xmpFilePath).toPath()).joinToString("\n")

        // Update rejection status
        val updatedContent = content.replace(Regex("rejected:\\w+"), "rejected:${isRejected.toString()}")

        // Write back to the XMP file
        Files.write(File(xmpFilePath).toPath(), updatedContent.toByteArray(), StandardOpenOption.TRUNCATE_EXISTING)
    }
}
package org.example

import com.drew.imaging.ImageMetadataReader
import com.drew.metadata.Directory
import java.io.File

class NefFileHandler {

    fun readNefFile(file: File): Map<String, Any> {
        val metadata = ImageMetadataReader.readMetadata(file)
        val metadataMap = mutableMapOf<String, Any>()

        for (directory in metadata.directories) {
            for (tag in directory.tags) {
                metadataMap[tag.tagName] = tag.description
            }
        }

        return metadataMap
    }

    fun readXmpFile(xmpFilePath: String): Map<String, Any> {
        val xmpFile = File(xmpFilePath)
        if (!xmpFile.exists()) {
            throw IllegalArgumentException("XMP file does not exist")
        }

        // Implement XMP reading logic here
        // For now, we'll assume a basic implementation

        val metadataMap = mutableMapOf<String, Any>()
        metadataMap["Title"] = "Example Title"
        metadataMap["Description"] = "Example Description"

        return metadataMap
    }
}
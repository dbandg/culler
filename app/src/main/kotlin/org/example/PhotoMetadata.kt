package org.example

/**
 * Data class to hold photo metadata, used by MetadataService and PhotoViewModel.
 * Defines the key data points managed by the culler app.
 *
 * @property starRating The star rating (0 to 5).
 * @property isRejected True if the photo is marked as rejected (culling).
 * @property hasSidecar Whether a metadata sidecar file was found.
 */
data class PhotoMetadata(
    val starRating: Int, 
    val isRejected: Boolean,
    val hasSidecar: Boolean = false
)
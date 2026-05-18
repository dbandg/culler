package org.example

import android.app.Application
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

class PhotoViewModel(application: Application) : AndroidViewModel(application) {

    // Keep MetadataService for later metadata operations if needed
    private val metadataService = MetadataService(application)
    private val photoList = MutableLiveData<List<Uri>>()
    private val isLoading = MutableLiveData<Boolean>()
    private var currentPhotoList: List<Uri> = emptyList()
    private var currentDirectoryUri: Uri? = null

    fun selectDirectory(directoryUri: Uri) {
        currentDirectoryUri = directoryUri
        isLoading.value = true

        val doc = DocumentFile.fromTreeUri(getApplication(), directoryUri)
        val uris = doc?.listFiles()
            ?.filter { it.isFile && (it.type?.startsWith("image/") == true) }
            ?.map { it.uri }
            ?: emptyList()

        currentPhotoList = uris
        photoList.value = uris
        isLoading.value = false
    }

    fun getPhotoList(): LiveData<List<Uri>> = photoList
    fun getIsLoading(): LiveData<Boolean> = isLoading

    // Legacy metadata methods remain but are file-based; implement Uri-based
    // variants later if needed.
}

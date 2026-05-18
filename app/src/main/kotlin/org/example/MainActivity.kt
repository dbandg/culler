package org.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import org.example.culler.R

class MainActivity : AppCompatActivity() {
    private lateinit var photoViewModel: PhotoViewModel

    private val openFolderLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri != null) {
            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            photoViewModel.selectDirectory(uri)
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, PhotoGalleryFragment())
                .commit()
        } else {
            Toast.makeText(this, R.string.no_folder_selected, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        photoViewModel = ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(application)
        ).get(PhotoViewModel::class.java)

        findViewById<Button>(R.id.choose_folder_button).setOnClickListener {
            openFolderLauncher.launch(null)
        }
    }
}

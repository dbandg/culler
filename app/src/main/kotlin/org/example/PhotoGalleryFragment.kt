package org.example

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import android.content.res.Configuration
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.example.culler.R

class PhotoGalleryFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var photoAdapter: PhotoAdapter
    private lateinit var viewModel: PhotoViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_thumbnail_gallery, container, false)
        recyclerView = view.findViewById(R.id.photo_recycler_view)
        setupRecyclerView()
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity()).get(PhotoViewModel::class.java)
        viewModel.getPhotoList().observe(viewLifecycleOwner) { photoList ->
            if (!photoList.isNullOrEmpty()) {
                photoAdapter.updatePhotos(photoList)
            } else {
                Toast.makeText(requireContext(), "No photos found in this directory.", Toast.LENGTH_LONG).show()
                photoAdapter.updatePhotos(emptyList())
            }
        }
    }

    private fun setupRecyclerView() {
        val orientation = resources.configuration.orientation
        val spanCount = if (orientation == Configuration.ORIENTATION_LANDSCAPE) 5 else 3
        val gridLayoutManager = androidx.recyclerview.widget.GridLayoutManager(requireContext(), spanCount)
        recyclerView.layoutManager = gridLayoutManager
        photoAdapter = PhotoAdapter(emptyList()) { uri ->
            // Open full-screen fragment
            val currentList = viewModel.getPhotoList().value.orEmpty()
            val index = currentList.indexOf(uri).coerceAtLeast(0)
            val fragment = FullPhotoFragment().apply {
                arguments = android.os.Bundle().apply {
                    putString("photo_uri", uri.toString())
                    putInt("photo_index", index)
                }
            }
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }
        recyclerView.adapter = photoAdapter
    }
}

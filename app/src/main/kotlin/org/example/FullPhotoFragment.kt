package org.example

import android.net.Uri
import android.os.Bundle
import android.graphics.RectF
import com.github.chrisbanes.photoview.PhotoView
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import coil.load
import org.example.culler.R
import kotlin.math.abs

class FullPhotoFragment : Fragment() {

    private lateinit var photoViewModel: PhotoViewModel
    private var photoList: List<Uri> = emptyList()
    private var selectedIndex = 0
    private lateinit var imageView: PhotoView
    private lateinit var titleView: TextView
    private lateinit var gestureDetector: GestureDetector
    private var isImageMovedOrZoomed = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_full_photo, container, false)
        val root = view
        imageView = view.findViewById(R.id.full_photo_image)
        titleView = view.findViewById(R.id.photo_title_view)
        val backButton = view.findViewById<ImageButton>(R.id.prev_photo_button)
        val nextButton = view.findViewById<ImageButton>(R.id.next_photo_button)
        val actionButton = view.findViewById<ImageButton>(R.id.action_button)

        photoViewModel = ViewModelProvider(requireActivity()).get(PhotoViewModel::class.java)
        photoList = photoViewModel.getPhotoList().value.orEmpty()
        selectedIndex = arguments?.getInt("photo_index") ?: 0
        if (selectedIndex !in photoList.indices) {
            val uriString = arguments?.getString("photo_uri")
            selectedIndex = photoList.indexOfFirst { it.toString() == uriString }.takeIf { it >= 0 } ?: 0
        }

        updatePhotoView()

        backButton.setOnClickListener { closeFullscreen() }
        nextButton.setOnClickListener { nextPhoto() }
        actionButton.setOnClickListener { closeFullscreen() }

        // Use PhotoView listeners: tap and matrix change
        imageView.setAllowParentInterceptOnEdge(false)
        imageView.setOnViewTapListener { _, _, _ -> toggleOverlayVisibility(root) }
        imageView.setOnMatrixChangeListener { rect: RectF ->
            // rect is the displayed image rect. If it's larger than the view or offset, consider it moved/zoomed.
            val viewW = imageView.width.toFloat()
            val viewH = imageView.height.toFloat()
            val epsilon = 1f
            val zoomed = rect.width() > viewW + epsilon || rect.height() > viewH + epsilon
            val offset = (abs(rect.left) > epsilon || abs(rect.top) > epsilon || abs(rect.right - viewW) > epsilon || abs(rect.bottom - viewH) > epsilon)
            isImageMovedOrZoomed = zoomed || offset
        }

        imageView.setAllowParentInterceptOnEdge(false)
        imageView.setOnViewTapListener { _, _, _ -> toggleOverlayVisibility(root) }
        imageView.setOnMatrixChangeListener { rect: RectF ->
            val viewW = imageView.width.toFloat()
            val viewH = imageView.height.toFloat()
            val epsilon = 1f
            val zoomed = rect.width() > viewW + epsilon || rect.height() > viewH + epsilon
            val offset = (abs(rect.left) > epsilon || abs(rect.top) > epsilon || abs(rect.right - viewW) > epsilon || abs(rect.bottom - viewH) > epsilon)
            isImageMovedOrZoomed = zoomed || offset
        }

        gestureDetector = GestureDetector(requireContext(), object : GestureDetector.SimpleOnGestureListener() {
            override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
                if (e1 == null || isImageMovedOrZoomed) return false
                val deltaX = e2.x - e1.x
                val deltaY = e2.y - e1.y
                val absDeltaX = abs(deltaX)
                val absDeltaY = abs(deltaY)
                val swipeThreshold = 100
                val velocityThreshold = 100

                if (absDeltaX > absDeltaY && absDeltaX > swipeThreshold && abs(velocityX) > velocityThreshold) {
                    if (deltaX < 0) nextPhoto() else previousPhoto()
                    return true
                }
                if (absDeltaY > absDeltaX && absDeltaY > swipeThreshold && abs(velocityY) > velocityThreshold) {
                    closeFullscreen()
                    return true
                }
                return false
            }
        })

        root.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            false
        }

        return view
    }

    override fun onResume() {
        super.onResume()
        enterFullscreenMode()
    }

    override fun onDestroyView() {
        exitFullscreenMode()
        super.onDestroyView()
    }

    private fun updatePhotoView() {
        if (photoList.isEmpty() || selectedIndex !in photoList.indices) {
            titleView.text = getString(R.string.ready_to_cull)
            imageView.setImageResource(R.drawable.placeholder_photo)
            return
        }

        val uri = photoList[selectedIndex]
        titleView.text = uri.lastPathSegment ?: getString(R.string.ready_to_cull)
        imageView.load(uri) {
            placeholder(R.drawable.placeholder_photo)
            error(R.drawable.placeholder_photo)
            crossfade(true)
        }
    }

    private fun nextPhoto() {
        if (photoList.isEmpty()) return
        selectedIndex = (selectedIndex + 1).coerceAtMost(photoList.lastIndex)
        updatePhotoView()
    }

    private fun previousPhoto() {
        if (photoList.isEmpty()) return
        selectedIndex = (selectedIndex - 1).coerceAtLeast(0)
        updatePhotoView()
    }

    private fun closeFullscreen() {
        parentFragmentManager.popBackStack()
    }

    private fun toggleOverlayVisibility(root: View) {
        val overlay = root.findViewById<View>(R.id.fullscreen_overlay)
        overlay.visibility = if (overlay.visibility == View.VISIBLE) View.GONE else View.VISIBLE
    }

    private fun enterFullscreenMode() {
        requireActivity().window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        )
        (requireActivity() as? AppCompatActivity)?.supportActionBar?.hide()
    }

    private fun exitFullscreenMode() {
        requireActivity().window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
        (requireActivity() as? AppCompatActivity)?.supportActionBar?.show()
    }
}

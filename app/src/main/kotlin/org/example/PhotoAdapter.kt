package org.example

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import coil.load
import org.example.culler.R
import android.net.Uri

class PhotoAdapter(
    private var photoList: List<Uri>,
    private val onClick: (Uri) -> Unit
) : RecyclerView.Adapter<PhotoAdapter.PhotoViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhotoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_thumbnail, parent, false)
        return PhotoViewHolder(view)
    }

    override fun onBindViewHolder(holder: PhotoViewHolder, position: Int) {
        holder.bind(photoList[position])
    }

    override fun getItemCount(): Int = photoList.size

    fun updatePhotos(newPhotos: List<Uri>) {
        photoList = newPhotos
        notifyDataSetChanged()
    }

    inner class PhotoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val rejectButton: ImageButton = itemView.findViewById(R.id.reject_button)
        private val imageView: ImageView = itemView.findViewById(R.id.thumbnail_image)

        init {
            rejectButton.setOnClickListener {
                Toast.makeText(itemView.context, "Photo Rejected!", Toast.LENGTH_SHORT).show()
            }
        }

        fun bind(photoUri: Uri) {
            imageView.contentDescription = "Thumbnail"
            imageView.load(photoUri) {
                placeholder(R.drawable.placeholder_photo)
                error(R.drawable.placeholder_photo)
            }
            itemView.setOnClickListener { onClick(photoUri) }
        }
    }
}

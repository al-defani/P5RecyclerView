package com.post158.p5recyclerview

import android.net.Uri
import android.view.LayoutInflater
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PostAdapter(
    private val posts: MutableList<Post>,
    private val onEdit: (Int) -> Unit,
    private val onDelete: (Int) -> Unit
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    inner class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageProfile: ImageView = itemView.findViewById(R.id.imageProfile)
        val textUsername: TextView = itemView.findViewById(R.id.textUsername)
        val imagePost: ImageView = itemView.findViewById(R.id.imagePost)
        val textCaption: TextView = itemView.findViewById(R.id.textCaption)
        val imageMore: ImageView = itemView.findViewById(R.id.imageMore)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]
        holder.textUsername.text = post.username
        holder.textCaption.text = post.caption
        holder.imageProfile.setImageResource(post.profileImage)

        if (post.imageUri != null) {
            holder.imagePost.setImageURI(post.imageUri)
        } else {
            holder.imagePost.setImageResource(post.postImage)
        }

        holder.imageMore.setOnClickListener { view ->
            showPopupMenu(view, position)
        }
    }

    override fun getItemCount(): Int = posts.size

    private fun showPopupMenu(view: View, position: Int) {
        val popup = PopupMenu(view.context, view)
        val inflater: MenuInflater = popup.menuInflater
        inflater.inflate(R.menu.menu_post, popup.menu)
        popup.setOnMenuItemClickListener { item: MenuItem ->
            when (item.itemId) {
                R.id.action_edit -> {
                    onEdit(position)
                    true
                }
                R.id.action_delete -> {
                    onDelete(position)
                    true
                }
                else -> false
            }
        }
        popup.show()
    }
}

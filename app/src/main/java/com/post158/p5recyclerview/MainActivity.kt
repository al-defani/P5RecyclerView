package com.post158.p5recyclerview

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.Window
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var postAdapter: PostAdapter
    private val posts = mutableListOf<Post>()
    private var selectedImageUri: Uri? = null
    private var editModeIndex: Int? = null
    private lateinit var ivPreview: ImageView
    private lateinit var currentDialog: Dialog

    companion object {
        private const val REQUEST_PICK_IMAGE = 101
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // === BAGIAN STORIES ===
        val recyclerStories = findViewById<RecyclerView>(R.id.recyclerStories)
        recyclerStories.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        val stories = listOf(
            Story("Joker", R.drawable.profile1),
            Story("Makoto", R.drawable.profile2),
            Story("Ryuji", R.drawable.profile3),
            Story("Ann", R.drawable.profile4),
            Story("Yuki", R.drawable.profile5),
            Story("Aegis", R.drawable.profile6),
            Story("Yuka", R.drawable.profile7),
        )
        recyclerStories.adapter = StoryAdapter(stories)

        val recyclerPosts = findViewById<RecyclerView>(R.id.recyclerPosts)
        recyclerPosts.layoutManager = LinearLayoutManager(this)

        posts.add(Post("Makoto", R.drawable.profile2, R.drawable.post1, "Deskripsi"))
        posts.add(Post("Ren", R.drawable.profile1, R.drawable.post2, "Deskripsi"))
        posts.add(Post("Aegis", R.drawable.profile6, R.drawable.post3, "Deskripsi"))
        posts.add(Post("Yuki", R.drawable.profile5, R.drawable.post4, "Deskripsi"))

        postAdapter = PostAdapter(
            posts,
            onEdit = { index -> showEditPostDialog(index) },
            onDelete = { index -> deletePost(index) }
        )
        recyclerPosts.adapter = postAdapter

        findViewById<FloatingActionButton>(R.id.fabAddPost).setOnClickListener {
            showAddPostDialog()
        }
    }

    private fun showAddPostDialog() {
        selectedImageUri = null
        editModeIndex = null

        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_add_post, null)
        dialog.setContentView(view)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        currentDialog = dialog

        val etUsername = view.findViewById<EditText>(R.id.etUsername)
        val etCaption = view.findViewById<EditText>(R.id.etCaption)
        val btnAddImage = view.findViewById<ImageButton>(R.id.btnAddImage)
        ivPreview = view.findViewById(R.id.ivPreview)
        val btnSave = view.findViewById<Button>(R.id.btnSave)

        btnSave.setBackgroundColor(resources.getColor(R.color.black, theme))
        btnSave.setTextColor(resources.getColor(android.R.color.white, theme))

        btnAddImage.setOnClickListener { openGallery() }

        btnSave.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val caption = etCaption.text.toString().trim()

            if (username.isEmpty() || caption.isEmpty()) {
                Toast.makeText(this, "Isi semua field", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newPost = Post(username, R.drawable.profile1, R.drawable.post1, caption)
            newPost.imageUri = selectedImageUri
            posts.add(0, newPost)
            postAdapter.notifyItemInserted(0)
            dialog.dismiss()
            Toast.makeText(this, "Postingan ditambahkan", Toast.LENGTH_SHORT).show()
        }

        dialog.show()
    }

    private fun showEditPostDialog(index: Int) {
        val post = posts[index]
        editModeIndex = index
        selectedImageUri = post.imageUri

        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_add_post, null)
        dialog.setContentView(view)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        currentDialog = dialog

        val etUsername = view.findViewById<EditText>(R.id.etUsername)
        val etCaption = view.findViewById<EditText>(R.id.etCaption)
        val btnAddImage = view.findViewById<ImageButton>(R.id.btnAddImage)
        ivPreview = view.findViewById(R.id.ivPreview)
        val btnSave = view.findViewById<Button>(R.id.btnSave)

        etUsername.setText(post.username)
        etCaption.setText(post.caption)
        if (post.imageUri != null) {
            ivPreview.setImageURI(post.imageUri)
        } else {
            ivPreview.setImageResource(post.postImage)
        }
        btnSave.text = "Simpan"

        btnSave.setBackgroundColor(resources.getColor(R.color.black, theme))
        btnSave.setTextColor(resources.getColor(android.R.color.white, theme))

        btnAddImage.setOnClickListener { openGallery() }

        btnSave.setOnClickListener {
            val newCaption = etCaption.text.toString().trim()
            val newUsername = etUsername.text.toString().trim()

            posts[index] = post.copy(username = newUsername, caption = newCaption).apply {
                imageUri = selectedImageUri
            }
            postAdapter.notifyItemChanged(index)
            dialog.dismiss()
            Toast.makeText(this, "Postingan diperbarui", Toast.LENGTH_SHORT).show()
        }

        dialog.show()
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, REQUEST_PICK_IMAGE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_PICK_IMAGE && resultCode == Activity.RESULT_OK) {
            selectedImageUri = data?.data
            selectedImageUri?.let { ivPreview.setImageURI(it) }
        }
    }

    private fun deletePost(index: Int) {
        posts.removeAt(index)
        postAdapter.notifyItemRemoved(index)
        Toast.makeText(this, "Postingan dihapus", Toast.LENGTH_SHORT).show()
    }
}

package com.post158.p5recyclerview

import android.net.Uri

data class Post(
    val username: String,
    val profileImage: Int,
    val postImage: Int,
    val caption: String,
    var imageUri: Uri? = null
)


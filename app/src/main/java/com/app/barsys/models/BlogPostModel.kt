package com.app.barsys.models

class BlogPostModel {
    var imageUrl = 0
    var title = ""
    var isLike = false
    var readTime = ""

    constructor(imageUrl: Int, title: String, isLike: Boolean, readTime: String) {
        this.imageUrl = imageUrl
        this.title = title
        this.isLike = isLike
        this.readTime = readTime
    }
}
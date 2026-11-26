package com.livetv.app.model

data class Channel(
    val id: String,
    val name: String,
    val logo: String,
    val group: String,
    val url: String,
    val country: String = "",
    val language: String = ""
)

data class Category(
    val id: String,
    val name: String,
    val icon: String,
    val channels: MutableList<Channel> = mutableListOf()
)

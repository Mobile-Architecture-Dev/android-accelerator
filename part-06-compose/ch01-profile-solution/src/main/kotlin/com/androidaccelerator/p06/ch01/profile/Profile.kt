package com.androidaccelerator.p06.ch01.profile

data class Profile(val name: String, val bio: String, val posts: Int, val followers: Int, val following: Int)

val ada = Profile(
    name = "Ada Lovelace",
    bio = "Writes programs for machines that don't exist yet.",
    posts = 42,
    followers = 1843,
    following = 7,
)

package com.orionst.homebookkeeper.api.auth

data class Account(
    val uid: String,
    val email: String,
    val verified: Boolean,
    val family: String? = null,
)

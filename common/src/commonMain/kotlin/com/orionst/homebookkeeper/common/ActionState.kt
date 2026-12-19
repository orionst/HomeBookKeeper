package com.orionst.homebookkeeper.common

data class ActionState(
    val busy: Boolean = false,
    val error: Problem? = null,
    val sent: Boolean = false,
)

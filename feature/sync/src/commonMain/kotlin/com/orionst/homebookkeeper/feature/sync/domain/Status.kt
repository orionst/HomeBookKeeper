package com.orionst.homebookkeeper.feature.sync.domain

enum class Status {
    LocalOnly,
    Synced,
    Syncing,
    Offline,
    Pending,
    Conflict,
    Error,
}

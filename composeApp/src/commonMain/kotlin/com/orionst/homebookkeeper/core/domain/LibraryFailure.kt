package com.orionst.homebookkeeper.core.domain

enum class Problem {
    Offline,
    Access,
    Credentials,
    Unverified,
    Limit,
    Invalid,
    Session,
    Storage,
    Other,
}

class LibraryFailure(val problem: Problem, cause: Throwable? = null) :
    Exception(problem.name, cause)

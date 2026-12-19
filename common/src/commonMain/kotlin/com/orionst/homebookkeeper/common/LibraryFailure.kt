package com.orionst.homebookkeeper.common

class LibraryFailure(val problem: Problem, cause: Throwable? = null) :
    Exception(problem.name, cause)

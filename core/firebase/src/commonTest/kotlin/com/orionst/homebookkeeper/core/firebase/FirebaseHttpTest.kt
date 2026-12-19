package com.orionst.homebookkeeper.core.firebase

import com.orionst.homebookkeeper.common.LibraryFailure
import com.orionst.homebookkeeper.common.Problem
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.test.runTest

class FirebaseHttpTest {
    @Test
    fun distinguishQuotaFromPermissionAndTransientErrors() = runTest {
        for ((code, problem) in
            listOf(403 to Problem.Access, 429 to Problem.Limit, 503 to Problem.Offline)) {
            HttpClient(
                    MockEngine {
                        respond("{}", HttpStatusCode.fromValue(code))
                    }
                )
                .use { client ->
                    val error = assertFailsWith<LibraryFailure> {
                        FirebaseHttp(FirebaseConfig(), client)
                            .request("https://example.invalid")
                    }
                    assertEquals(problem, error.problem)
                }
        }
    }
}

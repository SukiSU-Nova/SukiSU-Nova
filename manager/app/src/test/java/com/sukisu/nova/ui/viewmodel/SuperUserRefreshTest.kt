package com.sukisu.nova.ui.viewmodel

import com.sukisu.nova.data.model.AppInfo
import com.sukisu.nova.data.model.AppList
import com.sukisu.nova.data.repository.SuperUserRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class SuperUserRefreshTest {
    @Test(timeout = 5000)
    fun manualRefreshRescansAfterAnOlderRequestAndUpdatesCache() = runBlocking {
        val cached = AppList(emptyList(), emptyList(), listOf(0))
        val updated = cached.copy()
        val started = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val requests = mutableListOf<Boolean>()
        val repo = object : SuperUserRepository {
            override suspend fun getAppList(force: Boolean): Result<AppList> {
                requests += force
                started.complete(Unit)
                release.await()
                // Simulate a missed package broadcast. Only a forced scan sees the change.
                return Result.success(if (force) updated else cached)
            }

            override suspend fun refreshProfiles(currentApps: List<AppInfo>) = error("Unexpected profile refresh")
        }

        val initial = async { SuperUserViewModel.loadApps(useCache = false, repo = repo) }
        started.await()
        val ordinary = async(start = CoroutineStart.UNDISPATCHED) {
            SuperUserViewModel.loadApps(useCache = false, repo = repo)
        }
        val manual = async(start = CoroutineStart.UNDISPATCHED) {
            SuperUserViewModel.loadApps(useCache = false, repo = repo, force = true)
        }
        release.complete(Unit)

        assertSame(cached, initial.await().getOrThrow())
        assertSame(cached, ordinary.await().getOrThrow())
        assertSame(updated, manual.await().getOrThrow())
        assertSame(updated, SuperUserViewModel.loadApps(useCache = true, repo = repo).getOrThrow())
        assertEquals(listOf(false, true), requests)
    }
}

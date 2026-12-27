package com.sabkavote.app.data

import com.sabkavote.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class ApiException(val statusCode: Int, override val message: String) : IOException(message)

class SabkaVoteRepository(
    private val baseUrl: String = BuildConfig.API_BASE_URL.trimEnd('/'),
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    suspend fun fetchPages(): List<VotePage> = withContext(Dispatchers.IO) {
        val req = Request.Builder().url("$baseUrl/api/pages?limit=200").get().build()
        val json = executeJson(req)
        val arr = json.optJSONArray("pages") ?: JSONArray()
        List(arr.length()) { i -> parsePage(arr.getJSONObject(i)) }
    }

    suspend fun fetchStats(): PlatformStats = withContext(Dispatchers.IO) {
        val req = Request.Builder().url("$baseUrl/api/stats").get().build()
        parseStats(executeJson(req))
    }

    suspend fun fetchPageDetail(pageId: String): PageDetailResponse = withContext(Dispatchers.IO) {
        val safeId = URLEncoder.encode(pageId, "UTF-8")
        val req = Request.Builder().url("$baseUrl/api/pages/$safeId").get().build()
        val json = executeJson(req)
        val page = parsePage(json.getJSONObject("page"))
        val arr = json.optJSONArray("spawnedPagesList") ?: JSONArray()
        PageDetailResponse(
            page = page,
            spawnedPagesList = List(arr.length()) { i -> parsePage(arr.getJSONObject(i)) },
        )
    }

    suspend fun fetchMyState(idToken: String): MeStateResponse = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url("$baseUrl/api/me/state")
            .header("Authorization", "Bearer $idToken")
            .get()
            .build()
        val json = executeJson(req)
        val myPageObj = json.optJSONObject("myVoterPage")
        val votesObj = json.optJSONObject("votes") ?: JSONObject()
        val votesMap = mutableMapOf<String, Int>()
        val keys = votesObj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            votesMap[k] = votesObj.optInt(k, 0)
        }
        MeStateResponse(
            myVoterPage = if (myPageObj != null) parsePage(myPageObj) else null,
            votes = votesMap,
        )
    }

    suspend fun castVote(pageId: String, value: Int, idToken: String): VoteResponse =
        withContext(Dispatchers.IO) {
            val safeId = URLEncoder.encode(pageId, "UTF-8")
            val body = JSONObject().put("value", value).toString().toRequestBody(jsonMedia)
            val req = Request.Builder()
                .url("$baseUrl/api/pages/$safeId/vote")
                .header("Authorization", "Bearer $idToken")
                .post(body)
                .build()
            val json = executeJson(req)
            val myPageObj = json.optJSONObject("myVoterPage")
            val statsObj = json.optJSONObject("stats")
            VoteResponse(
                page = parsePage(json.getJSONObject("page")),
                vote = json.optInt("vote", 0),
                autoPageCreated = json.optBoolean("autoPageCreated", false),
                myVoterPage = if (myPageObj != null) parsePage(myPageObj) else null,
                stats = if (statsObj != null) parseStats(statsObj) else null,
            )
        }

    suspend fun createPage(
        title: String,
        handle: String,
        age: Int,
        city: String,
        hometown: String,
        jobRole: String,
        company: String,
        photoKey: String,
        description: String,
        category: String,
        avatarColor: String,
        idToken: String,
    ): VotePage = withContext(Dispatchers.IO) {
        val body = JSONObject()
            .put("title", title)
            .put("handle", handle)
            .put("age", age)
            .put("city", city)
            .put("hometown", hometown)
            .put("jobRole", jobRole)
            .put("company", company)
            .put("photoKey", photoKey)
            .put("description", description)
            .put("category", category)
            .put("avatarColor", avatarColor)
            .toString()
            .toRequestBody(jsonMedia)
        val req = Request.Builder()
            .url("$baseUrl/api/pages")
            .header("Authorization", "Bearer $idToken")
            .post(body)
            .build()
        parsePage(executeJson(req).getJSONObject("page"))
    }

    suspend fun updatePage(
        pageId: String,
        title: String,
        age: Int,
        city: String,
        hometown: String,
        jobRole: String,
        company: String,
        photoKey: String,
        description: String,
        category: String,
        avatarColor: String,
        idToken: String,
    ): VotePage = withContext(Dispatchers.IO) {
        val safeId = URLEncoder.encode(pageId, "UTF-8")
        val body = JSONObject()
            .put("title", title)
            .put("age", age)
            .put("city", city)
            .put("hometown", hometown)
            .put("jobRole", jobRole)
            .put("company", company)
            .put("photoKey", photoKey)
            .put("description", description)
            .put("category", category)
            .put("avatarColor", avatarColor)
            .toString()
            .toRequestBody(jsonMedia)
        val req = Request.Builder()
            .url("$baseUrl/api/pages/$safeId")
            .header("Authorization", "Bearer $idToken")
            .patch(body)
            .build()
        parsePage(executeJson(req).getJSONObject("page"))
    }

    suspend fun deletePage(pageId: String, idToken: String) = withContext(Dispatchers.IO) {
        val safeId = URLEncoder.encode(pageId, "UTF-8")
        val req = Request.Builder()
            .url("$baseUrl/api/pages/$safeId")
            .header("Authorization", "Bearer $idToken")
            .delete()
            .build()
        executeJson(req)
        Unit
    }

    fun shareUrlFor(pageId: String): String =
        "$baseUrl/?page=${URLEncoder.encode(pageId, "UTF-8")}"

    private fun executeJson(request: Request): JSONObject {
        client.newCall(request).execute().use { res ->
            val raw = res.body?.string().orEmpty()
            val parsed = try {
                if (raw.isBlank()) JSONObject() else JSONObject(raw)
            } catch (_: Exception) {
                JSONObject()
            }
            if (!res.isSuccessful) {
                val msg = parsed.optString("error").ifBlank { "Request failed (${res.code})" }
                throw ApiException(res.code, msg)
            }
            return parsed
        }
    }

    private fun parsePage(o: JSONObject): VotePage = VotePage(
        id = o.optString("id"),
        title = o.optString("title"),
        handle = o.optString("handle"),
        age = o.optInt("age", 0),
        city = o.optString("city"),
        hometown = o.optString("hometown"),
        jobRole = o.optString("jobRole"),
        company = o.optString("company"),
        photoKey = o.optString("photoKey"),
        photoUrl = o.optString("photoUrl"),
        verified = o.optBoolean("verified", false),
        description = o.optString("description"),
        category = o.optString("category", "People"),
        avatarColor = o.optString("avatarColor", "indigo"),
        ownerId = o.optString("ownerId"),
        ownerName = o.optString("ownerName"),
        isPublic = o.optBoolean("isPublic", true),
        isAutoVoterPage = o.optBoolean("isAutoVoterPage", false),
        originPageId = o.optString("originPageId"),
        originPageTitle = o.optString("originPageTitle"),
        likes = o.optInt("likes", 0),
        dislikes = o.optInt("dislikes", 0),
        totalVotes = o.optInt("totalVotes", 0),
        score = o.optInt("score", 0),
        spawnedPages = o.optInt("spawnedPages", 0),
        createdAt = o.optString("createdAt"),
        updatedAt = o.optString("updatedAt"),
    )

    private fun parseStats(o: JSONObject): PlatformStats = PlatformStats(
        totalPages = o.optInt("totalPages", 0),
        autoVoterPages = o.optInt("autoVoterPages", 0),
        totalVotes = o.optInt("totalVotes", 0),
        totalLikes = o.optInt("totalLikes", 0),
        totalDislikes = o.optInt("totalDislikes", 0),
    )
}

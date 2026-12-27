package com.sudipdas.clearmail.data.remote

import android.util.Base64
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

data class GmailListResponse(
    val messages: List<GmailMessageRef>? = null,
    val nextPageToken: String? = null
)

data class GmailMessageRef(
    val id: String,
    val threadId: String
)

data class GmailMessageDetail(
    val id: String,
    val snippet: String? = null,
    val sizeEstimate: Long? = null,
    val internalDate: String? = null,
    val labelIds: List<String>? = null,
    val payload: GmailPayload? = null
)

data class GmailPayload(
    val headers: List<GmailHeader>? = null
)

data class GmailHeader(
    val name: String,
    val value: String
)

data class GmailSendRequest(
    val raw: String
)

data class GmailFilterRequest(
    val criteria: GmailFilterCriteria,
    val action: GmailFilterAction
)

data class GmailFilterCriteria(
    val from: String
)

data class GmailFilterAction(
    val removeLabelIds: List<String> = listOf("INBOX"),
    val addLabelIds: List<String> = listOf("TRASH")
)

interface GmailApiService {
    @GET("gmail/v1/users/me/messages")
    suspend fun listMessages(
        @Header("Authorization") authHeader: String,
        @Query("maxResults") maxResults: Int = 50,
        @Query("q") query: String = "in:inbox"
    ): GmailListResponse

    @GET("gmail/v1/users/me/messages/{id}")
    suspend fun getMessageMetadata(
        @Header("Authorization") authHeader: String,
        @Path("id") messageId: String,
        @Query("format") format: String = "metadata",
        @Query("metadataHeaders") headers: List<String> = listOf("From", "Subject", "Date", "List-Unsubscribe")
    ): GmailMessageDetail

    @POST("gmail/v1/users/me/messages/{id}/trash")
    suspend fun trashMessage(
        @Header("Authorization") authHeader: String,
        @Path("id") messageId: String
    ): GmailMessageDetail

    @DELETE("gmail/v1/users/me/messages/{id}")
    suspend fun deleteMessagePermanently(
        @Header("Authorization") authHeader: String,
        @Path("id") messageId: String
    )

    @POST("gmail/v1/users/me/messages/send")
    suspend fun sendMessage(
        @Header("Authorization") authHeader: String,
        @Body request: GmailSendRequest
    ): GmailMessageRef

    @POST("gmail/v1/users/me/settings/filters")
    suspend fun createFilter(
        @Header("Authorization") authHeader: String,
        @Body request: GmailFilterRequest
    )

    companion object {
        fun create(): GmailApiService {
            val client = OkHttpClient.Builder().build()
            return Retrofit.Builder()
                .baseUrl("https://gmail.googleapis.com/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(GmailApiService::class.java)
        }

        fun buildRawEmail(fromEmail: String, toEmail: String, subject: String, body: String): String {
            val rfc2822 = buildString {
                append("From: $fromEmail\r\n")
                append("To: $toEmail\r\n")
                append("Subject: =?UTF-8?B?${Base64.encodeToString(subject.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)}?=\r\n")
                append("MIME-Version: 1.0\r\n")
                append("Content-Type: text/plain; charset=UTF-8\r\n\r\n")
                append(body)
            }
            return Base64.encodeToString(
                rfc2822.toByteArray(Charsets.UTF_8),
                Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
            )
        }
    }
}

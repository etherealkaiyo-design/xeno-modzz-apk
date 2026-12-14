package com.example.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

    @POST("api/auth/verify")
    suspend fun verifyKey(@Body request: VerifyKeyRequest): VerifyKeyResponse

    @POST("api/security/tamper-report")
    suspend fun reportTamper(@Body request: TamperReportRequest): TamperReportResponse

    @POST("api/start")
    suspend fun startBot(@Body request: BotStartRequest): BotStatusResponse

    @POST("api/stop")
    suspend fun stopBot(@Body request: BotStopRequest): BotStatusResponse

    @GET("api/status")
    suspend fun getBotStatus(@Query("device_id") deviceId: String): BotStatusResponse

    @POST("api/accounts/generate")
    suspend fun generateAccounts(@Body request: GenerateAccountsRequest): AccountsResponse

    @POST("api/guild/join")
    suspend fun joinGuild(@Body request: JoinGuildRequest): QuickActionResponse

    @POST("api/guild/glory")
    suspend fun checkGuildGlory(@Body request: GuildGloryRequest): GuildGloryResponse

    @GET("api/accounts")
    suspend fun getAccounts(
        @Query("device_id") deviceId: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 25
    ): AccountsResponse

    @POST("api/accounts/import")
    suspend fun importAccounts(@Body request: ImportAccountsRequest): AccountsResponse

    @POST("api/accounts/delete")
    suspend fun deleteAccounts(@Body request: DeleteAccountsRequest): QuickActionResponse

    @POST("api/support/send")
    suspend fun sendSupport(@Body request: SendSupportRequest): SupportResponse

    @GET("api/support/inbox")
    suspend fun getSupportInbox(@Query("device_id") deviceId: String): SupportInboxResponse

    // All-in-One Admin Control (only when is_admin == true)
    @GET("api/admin/users")
    suspend fun getAdminUsers(
        @Query("admin_device_id") adminDeviceId: String,
        @Query("query") query: String = "",
        @Query("page") page: Int = 1
    ): AdminUsersResponse

    @POST("api/admin/user/action")
    suspend fun performAdminUserAction(@Body request: AdminUserActionRequest): QuickActionResponse

    @POST("api/admin/genkey")
    suspend fun generateKeys(@Body request: GenerateKeysRequest): GenerateKeysResponse

    @GET("api/admin/support")
    suspend fun getAdminSupportTickets(
        @Query("admin_device_id") adminDeviceId: String
    ): SupportInboxResponse

    @POST("api/admin/support/reply")
    suspend fun replySupportTicket(
        @Body request: AdminSupportReplyRequest
    ): QuickActionResponse
}

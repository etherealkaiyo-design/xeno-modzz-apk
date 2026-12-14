package com.example.network

import androidx.compose.runtime.Immutable
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class VerifyKeyRequest(
    @Json(name = "key") val key: String,
    @Json(name = "device_id") val deviceId: String
)

@JsonClass(generateAdapter = true)
data class VerifyKeyResponse(
    @Json(name = "valid") val valid: Boolean = false,
    @Json(name = "is_admin") val isAdmin: Boolean = false,
    @Json(name = "error") val error: String? = null,
    @Json(name = "user_id") val userId: String = "",
    @Json(name = "key_code") val keyCode: String = "",
    @Json(name = "expires_at") val expiresAt: String = "",
    @Json(name = "remaining_time") val remainingTime: String = "",
    @Json(name = "device_locked") val deviceLocked: Boolean = true,
    @Json(name = "server_online") val serverOnline: Boolean = true,
    @Json(name = "warnings") val warnings: Int = 0,
    @Json(name = "blocked") val blocked: Boolean = false,
    @Json(name = "message") val message: String? = null
)

@JsonClass(generateAdapter = true)
data class TamperReportRequest(
    @Json(name = "key") val key: String,
    @Json(name = "device_id") val deviceId: String,
    @Json(name = "reason") val reason: String
)

@JsonClass(generateAdapter = true)
data class TamperReportResponse(
    @Json(name = "warnings") val warnings: Int = 1,
    @Json(name = "blocked") val blocked: Boolean = false,
    @Json(name = "message") val message: String? = null
)

@JsonClass(generateAdapter = true)
data class GenerateAccountsRequest(
    @Json(name = "server") val server: String,
    @Json(name = "count") val count: Int,
    @Json(name = "fast_mode") val fastMode: Boolean,
    @Json(name = "device_id") val deviceId: String
)

@JsonClass(generateAdapter = true)
data class JoinGuildRequest(
    @Json(name = "guild_id") val guildId: String,
    @Json(name = "uids") val uids: List<String>,
    @Json(name = "device_id") val deviceId: String
)

@JsonClass(generateAdapter = true)
data class GuildGloryRequest(
    @Json(name = "guild_id") val guildId: String,
    @Json(name = "device_id") val deviceId: String
)

@JsonClass(generateAdapter = true)
data class GuildGloryResponse(
    @Json(name = "guild_id") val guildId: String = "",
    @Json(name = "guild_name") val guildName: String = "",
    @Json(name = "level") val level: Int = 1,
    @Json(name = "glory_points") val gloryPoints: Long = 0L,
    @Json(name = "members_count") val membersCount: Int = 0,
    @Json(name = "max_members") val maxMembers: Int = 50,
    @Json(name = "region") val region: String = "IND"
)

@JsonClass(generateAdapter = true)
data class BotStartRequest(
    @Json(name = "mode") val mode: String, // "BR" or "CS"
    @Json(name = "server") val server: String,
    @Json(name = "squad_uids") val squadUids: List<String> = emptyList(),
    @Json(name = "rounds") val rounds: String = "Unlimited",
    @Json(name = "device_id") val deviceId: String
)

@JsonClass(generateAdapter = true)
data class BotStopRequest(
    @Json(name = "device_id") val deviceId: String
)

@JsonClass(generateAdapter = true)
data class BotStatusResponse(
    @Json(name = "running") val running: Boolean = false,
    @Json(name = "mode") val mode: String = "BR",
    @Json(name = "current_round") val currentRound: Int = 0,
    @Json(name = "total_rounds") val totalRounds: String = "Unlimited",
    @Json(name = "queue_position") val queuePosition: Int = 0,
    @Json(name = "elapsed_seconds") val elapsedSeconds: Int = 0,
    @Json(name = "progress") val progress: Float = 0f,
    @Json(name = "server") val server: String = "IND",
    @Json(name = "server_online") val serverOnline: Boolean = true,
    @Json(name = "key_remaining") val keyRemaining: String = "23h 45m left",
    @Json(name = "console_logs") val consoleLogs: List<String> = emptyList()
)

@Immutable
@JsonClass(generateAdapter = true)
data class AccountDto(
    @Json(name = "uid") val uid: String,
    @Json(name = "nickname") val nickname: String,
    @Json(name = "server") val server: String,
    @Json(name = "password") val password: String = "",
    @Json(name = "avatar_index") val avatarIndex: Int = 0
)

@JsonClass(generateAdapter = true)
data class AccountsResponse(
    @Json(name = "accounts") val accounts: List<AccountDto> = emptyList(),
    @Json(name = "page") val page: Int = 1,
    @Json(name = "has_more") val hasMore: Boolean = false
)

@JsonClass(generateAdapter = true)
data class ImportAccountsRequest(
    @Json(name = "accounts") val accounts: List<AccountDto>,
    @Json(name = "device_id") val deviceId: String
)

@JsonClass(generateAdapter = true)
data class DeleteAccountsRequest(
    @Json(name = "uids") val uids: List<String>,
    @Json(name = "delete_all") val deleteAll: Boolean = false,
    @Json(name = "device_id") val deviceId: String
)

@JsonClass(generateAdapter = true)
data class QuickActionResponse(
    @Json(name = "success") val success: Boolean = true,
    @Json(name = "message") val message: String = ""
)

@JsonClass(generateAdapter = true)
data class SendSupportRequest(
    @Json(name = "user_id") val userId: String,
    @Json(name = "device_id") val deviceId: String,
    @Json(name = "note") val note: String,
    @Json(name = "image_base64") val imageBase64: String? = null
)

@JsonClass(generateAdapter = true)
data class SupportResponse(
    @Json(name = "success") val success: Boolean = true,
    @Json(name = "ticket_id") val ticketId: String? = null,
    @Json(name = "message") val message: String = ""
)

@Immutable
@JsonClass(generateAdapter = true)
data class SupportTicketDto(
    @Json(name = "ticket_id") val ticketId: String,
    @Json(name = "user_id") val userId: String = "",
    @Json(name = "device_id") val deviceId: String = "",
    @Json(name = "note") val note: String = "",
    @Json(name = "image_base64") val imageBase64: String? = null,
    @Json(name = "admin_reply") val adminReply: String? = null,
    @Json(name = "timestamp") val timestamp: String = ""
)

@JsonClass(generateAdapter = true)
data class SupportInboxResponse(
    @Json(name = "tickets") val tickets: List<SupportTicketDto> = emptyList()
)

// All-in-One Admin Control Models (only when is_admin == true)
@Immutable
@JsonClass(generateAdapter = true)
data class AdminUserDto(
    @Json(name = "name") val name: String,
    @Json(name = "user_id") val userId: String,
    @Json(name = "key_code") val keyCode: String,
    @Json(name = "key_expiry") val keyExpiry: String,
    @Json(name = "device_locked") val deviceLocked: Boolean = true,
    @Json(name = "device_id") val deviceId: String = "",
    @Json(name = "tamper_warnings") val tamperWarnings: Int = 0,
    @Json(name = "is_blocked") val isBlocked: Boolean = false,
    @Json(name = "is_revoked") val isRevoked: Boolean = false
)

@JsonClass(generateAdapter = true)
data class AdminUsersResponse(
    @Json(name = "users") val users: List<AdminUserDto> = emptyList(),
    @Json(name = "page") val page: Int = 1,
    @Json(name = "has_more") val hasMore: Boolean = false
)

@JsonClass(generateAdapter = true)
data class AdminUserActionRequest(
    @Json(name = "target_user_id") val targetUserId: String,
    @Json(name = "action") val action: String, // block, unblock, reset_warnings, reset_device, extend_days, reset_2h, revoke
    @Json(name = "days") val days: Int? = null,
    @Json(name = "admin_device_id") val adminDeviceId: String
)

@JsonClass(generateAdapter = true)
data class GenerateKeysRequest(
    @Json(name = "days") val days: Int,
    @Json(name = "count") val count: Int,
    @Json(name = "admin_device_id") val adminDeviceId: String
)

@Immutable
@JsonClass(generateAdapter = true)
data class GeneratedKeyDto(
    @Json(name = "key_code") val keyCode: String,
    @Json(name = "duration_label") val durationLabel: String
)

@JsonClass(generateAdapter = true)
data class GenerateKeysResponse(
    @Json(name = "keys") val keys: List<GeneratedKeyDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AdminSupportReplyRequest(
    @Json(name = "ticket_id") val ticketId: String,
    @Json(name = "reply") val reply: String,
    @Json(name = "admin_device_id") val adminDeviceId: String
)

package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.BuildConfig
import com.example.network.AccountDto
import com.example.network.AccountsResponse
import com.example.network.AdminSupportReplyRequest
import com.example.network.AdminUserActionRequest
import com.example.network.AdminUserDto
import com.example.network.AdminUsersResponse
import com.example.network.BotStartRequest
import com.example.network.BotStatusResponse
import com.example.network.BotStopRequest
import com.example.network.DeleteAccountsRequest
import com.example.network.GenerateAccountsRequest
import com.example.network.GenerateKeysRequest
import com.example.network.GeneratedKeyDto
import com.example.network.GuildGloryRequest
import com.example.network.GuildGloryResponse
import com.example.network.ImportAccountsRequest
import com.example.network.JoinGuildRequest
import com.example.network.NetworkClient
import com.example.network.SendSupportRequest
import com.example.network.SupportResponse
import com.example.network.SupportTicketDto
import com.example.network.TamperReportRequest
import com.example.network.TamperReportResponse
import com.example.network.VerifyKeyRequest
import com.example.network.VerifyKeyResponse
import com.example.security.SecurityCheck
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.ByteArrayOutputStream
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class XenoRepository(
    private val context: Context,
    private val preferences: AppPreferences
) {
    private val deviceId: String by lazy { SecurityCheck.getDeviceId(context) }

    // In-memory preview fallback tickets when running against placeholder host
    private val previewTickets = mutableListOf(
        SupportTicketDto(
            ticketId = "XENO-TCK-1042",
            userId = "CARLOS-MODZ-ZX6L-7D4E",
            deviceId = "PREVIEW-DEVICE",
            note = "Guild Glory check screenshot attached.",
            adminReply = "Verified! Your +6h server session is active.",
            timestamp = "Today • 11:20 AM"
        )
    )

    private fun isPlaceholderHost(): Boolean {
        return NetworkClient.currentBaseUrl().contains("api.xenomodzz.example.com", ignoreCase = true)
    }

    suspend fun syncServerConfigFromFirebase(): String? = withContext(Dispatchers.IO) {
        try {
            val snapshot = withTimeoutOrNull(4500L) {
                suspendCancellableCoroutine { cont ->
                    FirebaseFirestore.getInstance()
                        .collection("config")
                        .document("server")
                        .get()
                        .addOnSuccessListener { doc ->
                            if (cont.isActive) cont.resume(doc)
                        }
                        .addOnFailureListener { e ->
                            if (cont.isActive) cont.resumeWithException(e)
                        }
                }
            } ?: return@withContext null

            val remoteUrl = snapshot.getString("base_url")?.trim()
            if (!remoteUrl.isNullOrBlank() && NetworkClient.isValidHttpsUrl(remoteUrl)) {
                NetworkClient.updateBaseUrl(remoteUrl)
                return@withContext NetworkClient.currentBaseUrl()
            }
            null
        } catch (_: Throwable) {
            null
        }
    }

    private fun api(certSha256: String, assetDigest: String) =
        NetworkClient.getService(
            deviceId = deviceId,
            certSha256 = certSha256,
            assetDigest = assetDigest
        )

    suspend fun verifyKey(
        key: String,
        certSha256: String,
        assetDigest: String
    ): Result<VerifyKeyResponse> = withContext(Dispatchers.IO) {
        val cleanedKey = key.trim().uppercase()
        if (cleanedKey.length < 6) {
            return@withContext Result.failure(
                IllegalArgumentException("Enter a valid key (e.g. XENO-XXXX-XXXX)")
            )
        }
        if (isPlaceholderHost()) {
            syncServerConfigFromFirebase()
        }
        try {
            val response = api(certSha256, assetDigest).verifyKey(
                VerifyKeyRequest(
                    key = cleanedKey,
                    deviceId = deviceId
                )
            )
            if (response.blocked) {
                preferences.recordTamperStrike(response.warnings.coerceAtLeast(3), blocked = true)
                return@withContext Result.success(response)
            }
            if (response.valid) {
                preferences.saveActivation(
                    licenseKey = cleanedKey,
                    isAdmin = response.isAdmin,
                    userId = response.userId.ifBlank { "CARLOS-MODZ-ZX6L-7D4E" },
                    expiryDate = response.expiresAt.ifBlank { "14 Dec 2026 • 09:15 PM" },
                    remainingTime = response.remainingTime.ifBlank { "23h 45m left" },
                    warnings = response.warnings,
                    blocked = response.blocked
                )
                Result.success(response)
            } else {
                val errMsg = when {
                    response.error.equals("device_locked", ignoreCase = true) ->
                        response.message ?: "Key is bound to another device (Single-Device Lock)."
                    else -> response.message ?: response.error ?: "License key rejected by server."
                }
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) {
            if (isPlaceholderHost()) {
                val session = preferences.sessionFlow.first()
                if (session.isPermanentlyBlocked) {
                    return@withContext Result.success(
                        VerifyKeyResponse(
                            valid = false,
                            warnings = 3,
                            blocked = true,
                            message = "Permanently Blocked by Anti-Tamper. Contact Admin."
                        )
                    )
                }
                val isAdminKey = cleanedKey.startsWith("XENO-ADMIN")
                val fallback = VerifyKeyResponse(
                    valid = true,
                    isAdmin = isAdminKey,
                    userId = if (isAdminKey) "ADMIN-XENO-ROOT-0001" else "CARLOS-MODZ-ZX6L-7D4E",
                    keyCode = cleanedKey,
                    expiresAt = "14 Dec 2026 • 09:15 PM",
                    remainingTime = "23h 45m left",
                    deviceLocked = true,
                    serverOnline = true,
                    warnings = session.tamperWarnings,
                    blocked = false,
                    message = if (isAdminKey) "Master Admin Unlocked ♡" else "Enjoy your journey ♡"
                )
                preferences.saveActivation(
                    licenseKey = cleanedKey,
                    isAdmin = fallback.isAdmin,
                    userId = fallback.userId,
                    expiryDate = fallback.expiresAt,
                    remainingTime = fallback.remainingTime,
                    warnings = fallback.warnings,
                    blocked = false
                )
                Result.success(fallback)
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun reportTamper(
        key: String,
        reason: String,
        certSha256: String,
        assetDigest: String
    ): TamperReportResponse = withContext(Dispatchers.IO) {
        try {
            val res = api(certSha256, assetDigest).reportTamper(
                TamperReportRequest(
                    key = key.ifBlank { "UNACTIVATED" },
                    deviceId = deviceId,
                    reason = reason
                )
            )
            preferences.recordTamperStrike(res.warnings, res.blocked)
            res
        } catch (_: Exception) {
            val current = preferences.sessionFlow.first()
            val nextWarnings = (current.tamperWarnings + 1).coerceAtMost(3)
            val blocked = nextWarnings >= 3
            preferences.recordTamperStrike(nextWarnings, blocked)
            TamperReportResponse(
                warnings = nextWarnings,
                blocked = blocked,
                message = if (blocked) {
                    "Permanently Blocked by Anti-Tamper. Contact Admin."
                } else {
                    "Security Warning $nextWarnings/3: Tampering detected. 3 warnings will permanently block your access."
                }
            )
        }
    }

    suspend fun startBot(
        mode: String,
        server: String,
        squadUids: List<String>,
        rounds: String,
        certSha256: String,
        assetDigest: String
    ): Result<BotStatusResponse> = withContext(Dispatchers.IO) {
        try {
            val res = api(certSha256, assetDigest).startBot(
                BotStartRequest(
                    mode = mode,
                    server = server,
                    squadUids = squadUids,
                    rounds = rounds,
                    deviceId = deviceId
                )
            )
            Result.success(res)
        } catch (e: Exception) {
            if (isPlaceholderHost()) {
                val squadNote = if (squadUids.isEmpty()) "All Squads" else "${squadUids.size} UIDs"
                val modeTitle = if (mode == "CS") "Clash Squad (CS)" else "BR Ranked (BR)"
                Result.success(
                    BotStatusResponse(
                        running = true,
                        mode = mode,
                        currentRound = 1,
                        totalRounds = rounds,
                        queuePosition = 1,
                        elapsedSeconds = 0,
                        progress = 0.14f,
                        server = server,
                        serverOnline = true,
                        keyRemaining = "23h 45m left",
                        consoleLogs = listOf(
                            "> Live Console Log:",
                            "[+] Starting $modeTitle Automation...",
                            "[+] Server: $server | Squads: $squadNote",
                            "[+] Queue Position: #1 | Target: $rounds",
                            "[+] Enjoy Grinding! ♡"
                        )
                    )
                )
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun stopBot(
        mode: String,
        server: String,
        certSha256: String,
        assetDigest: String
    ): Result<BotStatusResponse> = withContext(Dispatchers.IO) {
        try {
            Result.success(api(certSha256, assetDigest).stopBot(BotStopRequest(deviceId)))
        } catch (e: Exception) {
            if (isPlaceholderHost()) {
                val modeTitle = if (mode == "CS") "Clash Squad (CS)" else "BR Ranked (BR)"
                Result.success(
                    BotStatusResponse(
                        running = false,
                        mode = mode,
                        currentRound = 4,
                        totalRounds = "Unlimited",
                        queuePosition = 0,
                        elapsedSeconds = 258,
                        progress = 0.68f,
                        server = server,
                        serverOnline = true,
                        keyRemaining = "23h 45m left",
                        consoleLogs = listOf(
                            "> Live Console Log:",
                            "[!] $modeTitle stopped by operator.",
                            "[+] Server: $server | Ready for next deployment."
                        )
                    )
                )
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun fetchBotStatus(
        mode: String,
        server: String,
        rounds: String,
        certSha256: String,
        assetDigest: String
    ): Result<BotStatusResponse> = withContext(Dispatchers.IO) {
        try {
            Result.success(api(certSha256, assetDigest).getBotStatus(deviceId))
        } catch (e: Exception) {
            if (isPlaceholderHost()) {
                val modeTitle = if (mode == "CS") "Clash Squad (CS)" else "BR Ranked (BR)"
                Result.success(
                    BotStatusResponse(
                        running = true,
                        mode = mode,
                        currentRound = 4,
                        totalRounds = rounds,
                        queuePosition = 1,
                        elapsedSeconds = 258,
                        progress = 0.68f,
                        server = server,
                        serverOnline = true,
                        keyRemaining = "23h 45m left",
                        consoleLogs = listOf(
                            "> Live Console Log:",
                            "[+] Running $modeTitle Automation...",
                            "[+] Server: $server | Queue: #1",
                            "[+] Round: 4 / $rounds",
                            "[+] Enjoy Grinding! ♡"
                        )
                    )
                )
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun generateAccounts(
        server: String,
        count: Int,
        fastMode: Boolean,
        certSha256: String,
        assetDigest: String
    ): Result<List<AccountDto>> = withContext(Dispatchers.IO) {
        try {
            val res = api(certSha256, assetDigest).generateAccounts(
                GenerateAccountsRequest(server, count, fastMode, deviceId)
            )
            Result.success(res.accounts)
        } catch (e: Exception) {
            if (isPlaceholderHost()) {
                val baseSeed = (System.currentTimeMillis() % 89999999L) + 10000000L
                val generated = (0 until count).map { idx ->
                    val uid = "${baseSeed + idx * 17}"
                    AccountDto(
                        uid = uid,
                        nickname = "XENO_${server}_${uid.takeLast(4)}",
                        server = server,
                        password = "XN#${uid.takeLast(6)}",
                        avatarIndex = idx % 5
                    )
                }
                Result.success(generated)
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun joinGuild(
        guildId: String,
        uids: List<String>,
        certSha256: String,
        assetDigest: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val res = api(certSha256, assetDigest).joinGuild(JoinGuildRequest(guildId, uids, deviceId))
            Result.success(res.message.ifBlank { "${uids.size} account(s) joined Guild #$guildId." })
        } catch (e: Exception) {
            if (isPlaceholderHost()) Result.success("${uids.size} account(s) queued to join Guild #$guildId.")
            else Result.failure(e)
        }
    }

    suspend fun checkGuildGlory(
        guildId: String,
        certSha256: String,
        assetDigest: String
    ): Result<GuildGloryResponse> = withContext(Dispatchers.IO) {
        try {
            Result.success(
                api(certSha256, assetDigest).checkGuildGlory(GuildGloryRequest(guildId, deviceId))
            )
        } catch (e: Exception) {
            if (isPlaceholderHost()) {
                Result.success(
                    GuildGloryResponse(
                        guildId = guildId,
                        guildName = "XENO_ELITE_CLAN",
                        level = 6,
                        gloryPoints = 489_240L,
                        membersCount = 46,
                        maxMembers = 50,
                        region = "IND"
                    )
                )
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun fetchAccounts(
        page: Int,
        certSha256: String,
        assetDigest: String
    ): Result<AccountsResponse> = withContext(Dispatchers.IO) {
        try {
            Result.success(api(certSha256, assetDigest).getAccounts(deviceId, page = page))
        } catch (e: Exception) {
            if (isPlaceholderHost()) {
                val list = if (page == 1) defaultRoster() else pagedExtraRoster(page)
                Result.success(AccountsResponse(accounts = list, page = page, hasMore = page < 2))
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun importAccounts(
        accounts: List<AccountDto>,
        certSha256: String,
        assetDigest: String
    ): Result<List<AccountDto>> = withContext(Dispatchers.IO) {
        try {
            val response = api(certSha256, assetDigest).importAccounts(
                ImportAccountsRequest(accounts = accounts, deviceId = deviceId)
            )
            Result.success(response.accounts)
        } catch (e: Exception) {
            if (isPlaceholderHost()) Result.success(accounts) else Result.failure(e)
        }
    }

    suspend fun deleteAccounts(
        uids: List<String>,
        deleteAll: Boolean,
        certSha256: String,
        assetDigest: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val res = api(certSha256, assetDigest).deleteAccounts(
                DeleteAccountsRequest(uids = uids, deleteAll = deleteAll, deviceId = deviceId)
            )
            Result.success(res.message.ifBlank { "Accounts deleted." })
        } catch (e: Exception) {
            if (isPlaceholderHost()) Result.success("Accounts deleted.") else Result.failure(e)
        }
    }

    suspend fun sendSupportTicket(
        userId: String,
        note: String,
        screenshotUri: Uri?,
        certSha256: String,
        assetDigest: String
    ): Result<SupportResponse> = withContext(Dispatchers.IO) {
        val encodedImage = screenshotUri?.let { encodeUriToBase64(it) }
        try {
            val response = api(certSha256, assetDigest).sendSupport(
                SendSupportRequest(
                    userId = userId,
                    deviceId = deviceId,
                    note = note,
                    imageBase64 = encodedImage
                )
            )
            Result.success(response)
        } catch (e: Exception) {
            if (isPlaceholderHost()) {
                val tckId = "XENO-TCK-${(System.currentTimeMillis() % 9000) + 1000}"
                previewTickets.add(
                    0,
                    SupportTicketDto(
                        ticketId = tckId,
                        userId = userId,
                        deviceId = deviceId,
                        note = note,
                        imageBase64 = encodedImage,
                        adminReply = null,
                        timestamp = "Just now"
                    )
                )
                Result.success(
                    SupportResponse(
                        success = true,
                        ticketId = tckId,
                        message = "Ticket $tckId queued for Owner review!"
                    )
                )
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun fetchSupportInbox(
        certSha256: String,
        assetDigest: String
    ): Result<List<SupportTicketDto>> = withContext(Dispatchers.IO) {
        try {
            Result.success(api(certSha256, assetDigest).getSupportInbox(deviceId).tickets)
        } catch (e: Exception) {
            if (isPlaceholderHost()) Result.success(previewTickets.toList())
            else Result.failure(e)
        }
    }

    // All-in-One Admin Control (only when is_admin == true)
    suspend fun fetchAdminUsers(
        query: String,
        page: Int,
        certSha256: String,
        assetDigest: String
    ): Result<AdminUsersResponse> = withContext(Dispatchers.IO) {
        try {
            Result.success(api(certSha256, assetDigest).getAdminUsers(deviceId, query, page))
        } catch (e: Exception) {
            if (isPlaceholderHost()) {
                val sample = listOf(
                    AdminUserDto("Carlos Modz", "CARLOS-MODZ-ZX6L-7D4E", "XENO-8842-K9P1", "23h 45m", true, "A9F4...81C2", 0, false, false),
                    AdminUserDto("Kaiyo VIP", "KAIYO-VIP-9921-A1B2", "XENO-4410-M2Q8", "6d 14h", true, "B2D1...09E4", 1, false, false),
                    AdminUserDto("Shadow Pro", "SHADOW-PRO-7710-C3D4", "XENO-1903-Z7L5", "29d 04h", false, "UNBOUND", 0, false, false),
                    AdminUserDto("Tamper Case", "SPAMMER-ALT-0042-F9E1", "XENO-0021-B8X0", "0h 00m", true, "C449...11D0", 3, true, true)
                ).filter {
                    query.isBlank() ||
                        it.name.contains(query, ignoreCase = true) ||
                        it.userId.contains(query, ignoreCase = true) ||
                        it.keyCode.contains(query, ignoreCase = true)
                }
                Result.success(AdminUsersResponse(users = sample, page = page, hasMore = false))
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun performAdminUserAction(
        targetUserId: String,
        action: String,
        days: Int?,
        certSha256: String,
        assetDigest: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val res = api(certSha256, assetDigest).performAdminUserAction(
                AdminUserActionRequest(
                    targetUserId = targetUserId,
                    action = action,
                    days = days,
                    adminDeviceId = deviceId
                )
            )
            Result.success(res.message.ifBlank { "Applied $action to $targetUserId" })
        } catch (e: Exception) {
            if (isPlaceholderHost()) {
                val desc = if (days != null) "$action (+${days}d)" else action
                Result.success("Applied $desc to $targetUserId")
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun generateKeys(
        days: Int,
        count: Int,
        certSha256: String,
        assetDigest: String
    ): Result<List<GeneratedKeyDto>> = withContext(Dispatchers.IO) {
        try {
            val res = api(certSha256, assetDigest).generateKeys(
                GenerateKeysRequest(days = days, count = count, adminDeviceId = deviceId)
            )
            Result.success(res.keys)
        } catch (e: Exception) {
            if (isPlaceholderHost()) {
                val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
                val keys = (1..count).map { idx ->
                    val seg1 = (1..4).map { chars[(System.nanoTime().toInt() + idx * 7 + it * 13).mod(chars.length)] }.joinToString("")
                    val seg2 = (1..4).map { chars[(System.nanoTime().toInt() + idx * 11 + it * 19).mod(chars.length)] }.joinToString("")
                    GeneratedKeyDto("XENO-$seg1-$seg2", "${days}d")
                }
                Result.success(keys)
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun fetchAdminSupportTickets(
        certSha256: String,
        assetDigest: String
    ): Result<List<SupportTicketDto>> = withContext(Dispatchers.IO) {
        try {
            Result.success(api(certSha256, assetDigest).getAdminSupportTickets(deviceId).tickets)
        } catch (e: Exception) {
            if (isPlaceholderHost()) Result.success(previewTickets.toList())
            else Result.failure(e)
        }
    }

    suspend fun replySupportTicket(
        ticketId: String,
        reply: String,
        certSha256: String,
        assetDigest: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val res = api(certSha256, assetDigest).replySupportTicket(
                AdminSupportReplyRequest(
                    ticketId = ticketId,
                    reply = reply,
                    adminDeviceId = deviceId
                )
            )
            Result.success(res.message.ifBlank { "Reply sent to $ticketId" })
        } catch (e: Exception) {
            if (isPlaceholderHost()) {
                val idx = previewTickets.indexOfFirst { it.ticketId == ticketId }
                if (idx >= 0) {
                    previewTickets[idx] = previewTickets[idx].copy(adminReply = reply)
                }
                Result.success("Reply delivered to $ticketId")
            } else {
                Result.failure(e)
            }
        }
    }

    private fun encodeUriToBase64(uri: Uri): String? {
        return runCatching {
            val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
            val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
            val compressed = if (decoded != null) {
                val maxDim = 1024
                val scale = minOf(maxDim.toFloat() / decoded.width, maxDim.toFloat() / decoded.height, 1f)
                val scaled = if (scale < 1f) {
                    Bitmap.createScaledBitmap(
                        decoded,
                        (decoded.width * scale).toInt().coerceAtLeast(1),
                        (decoded.height * scale).toInt().coerceAtLeast(1),
                        true
                    )
                } else {
                    decoded
                }
                ByteArrayOutputStream().use { out ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, 78, out)
                    out.toByteArray()
                }
            } else {
                rawBytes
            }
            Base64.encodeToString(compressed, Base64.NO_WRAP)
        }.getOrNull()
    }

    fun defaultRoster(): List<AccountDto> = listOf(
        AccountDto(uid = "8492702874", nickname = "KAIYO FF", server = "IND", avatarIndex = 0),
        AccountDto(uid = "7548392012", nickname = "RDX_ARMY", server = "ME", avatarIndex = 1),
        AccountDto(uid = "6683921120", nickname = "LEGEND_07", server = "IND", avatarIndex = 2),
        AccountDto(uid = "9930217765", nickname = "XENO_GAMER", server = "BR", avatarIndex = 3),
        AccountDto(uid = "7723459981", nickname = "FF_DEVIL", server = "ME", avatarIndex = 4)
    )

    private fun pagedExtraRoster(page: Int): List<AccountDto> = listOf(
        AccountDto(uid = "5190238${page}01", nickname = "VIPER_IND_$page", server = "IND", avatarIndex = 0),
        AccountDto(uid = "5190238${page}02", nickname = "KIRA_SG_$page", server = "SG", avatarIndex = 1),
        AccountDto(uid = "5190238${page}03", nickname = "ZERO_BD_$page", server = "BD", avatarIndex = 2),
        AccountDto(uid = "5190238${page}04", nickname = "ACE_PK_$page", server = "PK", avatarIndex = 3)
    )
}

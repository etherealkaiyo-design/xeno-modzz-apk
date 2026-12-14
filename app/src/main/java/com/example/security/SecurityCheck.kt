package com.example.security

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Debug
import android.provider.Settings
import androidx.compose.runtime.Immutable
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.util.zip.ZipFile
import kotlin.system.exitProcess

@Immutable
data class SecurityStatus(
    val isSecure: Boolean,
    val isPackageValid: Boolean,
    val isLabelValid: Boolean,
    val isSignatureValid: Boolean,
    val isAssetsIntegrityValid: Boolean,
    val isDebuggerFree: Boolean,
    val isDebuggableBuild: Boolean,
    val certSha256: String,
    val certShortFingerprint: String,
    val assetManifestDigest: String,
    val checkedZipEntries: Int,
    val statusLabel: String
)

object SecurityCheck {

    private const val EXPECTED_APP_LABEL = "XENO MODZZ"

    /**
     * Runs startup and periodic integrity checks on Dispatchers.IO:
     * 1. Exact applicationId & applicationLabel ("XENO MODZZ") match.
     * 2. APK signing certificate SHA-256 verification against RELEASE_CERT_SHA256.
     * 3. ZipFile CRC integrity check over classes.dex, resources.arsc, res/drawable*, res/mipmap*.
     * 4. Rejects FLAG_DEBUGGABLE and active debuggers in release builds.
     */
    suspend fun verifyAppIntegrity(context: Context): SecurityStatus = withContext(Dispatchers.IO) {
        val packageValid = context.packageName == BuildConfig.APPLICATION_ID
        val appLabel = runCatching {
            context.packageManager.getApplicationLabel(context.applicationInfo).toString()
        }.getOrDefault("")
        val labelValid = appLabel == EXPECTED_APP_LABEL

        val certSha256 = getApkSigningSha256(context)
        val expectedSha = BuildConfig.RELEASE_CERT_SHA256.trim().uppercase()
        val signatureValid = when {
            certSha256.isBlank() -> false
            expectedSha.isNotEmpty() -> certSha256.equals(expectedSha, ignoreCase = true)
            else -> true
        }

        val (assetsValid, assetDigest, checkedCount) = verifyApkZipIntegrity(context)

        val isDebuggableBuild = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val isDebuggerAttached = Debug.isDebuggerConnected() || Debug.waitingForDebugger()
        val debuggerFree = if (BuildConfig.DEBUG) true else (!isDebuggableBuild && !isDebuggerAttached)

        val isSecure = packageValid && labelValid && signatureValid && assetsValid && debuggerFree
        val shortFp = if (certSha256.length >= 17) {
            "${certSha256.take(11)}...${certSha256.takeLast(5)}"
        } else {
            certSha256.ifBlank { "UNAVAILABLE" }
        }

        val label = when {
            !packageValid -> "Tamper Detected (Package ID Mismatch)"
            !labelValid -> "Tamper Detected (App Label Modified)"
            !signatureValid -> "Tamper Detected (Signature Mismatch)"
            !assetsValid -> "Tamper Detected (Resource/DEX Modified)"
            !debuggerFree -> "Tamper Detected (Debugger / Debuggable)"
            else -> "All Systems Secure"
        }

        SecurityStatus(
            isSecure = isSecure,
            isPackageValid = packageValid,
            isLabelValid = labelValid,
            isSignatureValid = signatureValid,
            isAssetsIntegrityValid = assetsValid,
            isDebuggerFree = debuggerFree,
            isDebuggableBuild = isDebuggableBuild,
            certSha256 = certSha256,
            certShortFingerprint = shortFp,
            assetManifestDigest = assetDigest,
            checkedZipEntries = checkedCount,
            statusLabel = label
        )
    }

    /**
     * Immediately terminates the process on tampered release builds.
     */
    fun enforceOrTerminate(activity: Activity, status: SecurityStatus) {
        if (!BuildConfig.DEBUG && !status.isSecure) {
            activity.finishAffinity()
            exitProcess(0)
        }
    }

    private fun verifyApkZipIntegrity(context: Context): Triple<Boolean, String, Int> {
        return try {
            val apkPath = context.packageCodePath
            if (apkPath.isNullOrBlank()) {
                return Triple(BuildConfig.DEBUG, "UNAVAILABLE", 0)
            }
            val digest = MessageDigest.getInstance("SHA-256")
            var hasDex = false
            var hasResources = false
            var checkedCount = 0

            ZipFile(apkPath).use { zip ->
                val entries = zip.entries().toList()
                    .filter { entry ->
                        val name = entry.name
                        (name.startsWith("classes") && name.endsWith(".dex")) ||
                            name == "resources.arsc" ||
                            name.startsWith("res/drawable") ||
                            name.startsWith("res/mipmap")
                    }
                    .sortedBy { it.name }

                for (entry in entries) {
                    if (entry.name.startsWith("classes") && entry.name.endsWith(".dex")) {
                        hasDex = true
                    }
                    if (entry.name == "resources.arsc") {
                        hasResources = true
                    }
                    val crc = entry.crc
                    if (crc < 0L) {
                        return Triple(false, "CORRUPT_CRC", checkedCount)
                    }
                    digest.update("${entry.name}:$crc;".toByteArray())
                    checkedCount++
                }
            }

            val computedDigest = digest.digest().joinToString("") { "%02X".format(it) }
            val expectedDigest = BuildConfig.EXPECTED_ASSET_DIGEST.trim().uppercase()
            val matchesExpected = expectedDigest.isEmpty() || computedDigest == expectedDigest
            val valid = hasDex && hasResources && checkedCount > 0 && matchesExpected
            Triple(valid, computedDigest.take(16), checkedCount)
        } catch (_: Exception) {
            Triple(BuildConfig.DEBUG, "UNAVAILABLE", 0)
        }
    }

    @Suppress("DEPRECATION")
    fun getApkSigningSha256(context: Context): String {
        return try {
            val pm = context.packageManager
            val packageName = context.packageName
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val pkgInfo = pm.getPackageInfo(
                    packageName,
                    PackageManager.GET_SIGNING_CERTIFICATES
                )
                val signingInfo = pkgInfo.signingInfo
                if (signingInfo == null) {
                    emptyArray()
                } else if (signingInfo.hasMultipleSigners()) {
                    signingInfo.apkContentsSigners
                } else {
                    signingInfo.signingCertificateHistory
                }
            } else {
                val pkgInfo = pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
                pkgInfo.signatures ?: emptyArray()
            }

            val firstSig = signatures.firstOrNull() ?: return ""
            val digest = MessageDigest.getInstance("SHA-256").digest(firstSig.toByteArray())
            digest.joinToString(":") { byte -> "%02X".format(byte) }
        } catch (_: Exception) {
            ""
        }
    }

    @SuppressLint("HardwareIds")
    fun getDeviceId(context: Context): String {
        val rawId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ).orEmpty()
        if (rawId.isBlank()) return "UNKNOWN-DEVICE"
        return rawId.uppercase()
    }
}

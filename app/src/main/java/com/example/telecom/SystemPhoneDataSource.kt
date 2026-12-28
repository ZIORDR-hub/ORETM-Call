package com.example.telecom

import android.Manifest
import android.app.role.RoleManager
import android.content.ContentProviderOperation
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.Build
import android.provider.CallLog
import android.provider.ContactsContract
import android.provider.Settings
import android.telecom.TelecomManager
import androidx.core.content.ContextCompat
import com.example.data.CallLogItem
import com.example.data.CallType
import com.example.data.ContactItem
import com.example.data.SpamCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

data class DialerPermissionsStatus(
    val isDefaultDialer: Boolean = false,
    val defaultDialerPackage: String = "",
    val readContacts: Boolean = false,
    val writeContacts: Boolean = false,
    val readCallLog: Boolean = false,
    val callPhone: Boolean = false,
    val recordAudio: Boolean = false,
    val drawOverlays: Boolean = false,
    val notificationAccess: Boolean = false
) {
    val allCoreGranted: Boolean
        get() = readContacts && readCallLog && callPhone && recordAudio
}

object SystemPhoneDataSource {
    val requiredRuntimePermissions: Array<String> = arrayOf(
        Manifest.permission.READ_CONTACTS,
        Manifest.permission.WRITE_CONTACTS,
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.CALL_PHONE,
        Manifest.permission.RECORD_AUDIO
    )

    fun isDefaultDialer(context: Context): Boolean {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val roleManager = context.getSystemService(RoleManager::class.java)
                roleManager?.isRoleHeld(RoleManager.ROLE_DIALER) == true
            } else {
                val tm = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
                tm?.defaultDialerPackage == context.packageName
            }
        }.getOrDefault(false)
    }

    fun getDefaultDialerPackage(context: Context): String = runCatching {
        val tm = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
        tm?.defaultDialerPackage.orEmpty().ifBlank { "none" }
    }.getOrDefault("unknown")

    fun hasCallPhonePermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) ==
            PackageManager.PERMISSION_GRANTED

    fun checkPermissions(context: Context): DialerPermissionsStatus {
        fun granted(perm: String) =
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED

        return DialerPermissionsStatus(
            isDefaultDialer = isDefaultDialer(context),
            defaultDialerPackage = getDefaultDialerPackage(context),
            readContacts = granted(Manifest.permission.READ_CONTACTS),
            writeContacts = granted(Manifest.permission.WRITE_CONTACTS),
            readCallLog = granted(Manifest.permission.READ_CALL_LOG),
            callPhone = granted(Manifest.permission.CALL_PHONE),
            recordAudio = granted(Manifest.permission.RECORD_AUDIO),
            drawOverlays = Settings.canDrawOverlays(context),
            notificationAccess = com.example.messaging.OretmMessageHub.hasNotificationAccess(context)
        )
    }

    fun createOverlayPermissionIntent(context: Context): Intent {
        return Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        )
    }

    fun createRequestDefaultDialerIntent(context: Context): Intent? {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val roleManager = context.getSystemService(RoleManager::class.java)
                if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_DIALER)) {
                    roleManager.createRequestRoleIntent(RoleManager.ROLE_DIALER)
                } else {
                    null
                }
            } else {
                Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).apply {
                    putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, context.packageName)
                }
            }
        }.getOrNull()
    }

    suspend fun loadDeviceContacts(context: Context): List<ContactItem> = withContext(Dispatchers.IO) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS)
            != PackageManager.PERMISSION_GRANTED
        ) return@withContext emptyList()

        val result = mutableListOf<ContactItem>()
        val seenPhones = mutableSetOf<String>()

        runCatching {
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.STARRED
            )
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} COLLATE NOCASE ASC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
                val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val starIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.STARRED)
                while (cursor.moveToNext() && result.size < 400) {
                    val rawNum = if (numIdx >= 0) cursor.getString(numIdx).orEmpty().trim() else ""
                    val digits = rawNum.filter { it.isDigit() }
                    if (digits.isEmpty() || !seenPhones.add(digits)) continue
                    val contactId = if (idIdx >= 0) cursor.getLong(idIdx) else digits.hashCode().toLong()
                    val name = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty().ifBlank { rawNum } else rawNum
                    val starred = if (starIdx >= 0) cursor.getInt(starIdx) == 1 else false
                    result.add(
                        ContactItem(
                            id = 1_000_000L + contactId,
                            name = name,
                            phone = rawNum,
                            subtitle = "Android",
                            isFavorite = starred,
                            avatarColorIndex = (name.hashCode() and 0x7FFFFFFF) % 6,
                            isFromDevice = true
                        )
                    )
                }
            }
        }
        result
    }

    suspend fun loadDeviceCallLogs(context: Context): List<CallLogItem> = withContext(Dispatchers.IO) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALL_LOG)
            != PackageManager.PERMISSION_GRANTED
        ) return@withContext emptyList()

        val result = mutableListOf<CallLogItem>()
        runCatching {
            val projection = arrayOf(
                CallLog.Calls._ID,
                CallLog.Calls.CACHED_NAME,
                CallLog.Calls.NUMBER,
                CallLog.Calls.TYPE,
                CallLog.Calls.DATE,
                CallLog.Calls.DURATION
            )
            context.contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                projection,
                null,
                null,
                "${CallLog.Calls.DATE} DESC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(CallLog.Calls._ID)
                val nameIdx = cursor.getColumnIndex(CallLog.Calls.CACHED_NAME)
                val numIdx = cursor.getColumnIndex(CallLog.Calls.NUMBER)
                val typeIdx = cursor.getColumnIndex(CallLog.Calls.TYPE)
                val dateIdx = cursor.getColumnIndex(CallLog.Calls.DATE)
                val durIdx = cursor.getColumnIndex(CallLog.Calls.DURATION)
                while (cursor.moveToNext() && result.size < 200) {
                    val id = if (idIdx >= 0) cursor.getLong(idIdx) else result.size.toLong()
                    val num = if (numIdx >= 0) cursor.getString(numIdx).orEmpty().trim() else ""
                    val name = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty().ifBlank { num.ifBlank { "Hidden" } } else num
                    val sysType = if (typeIdx >= 0) cursor.getInt(typeIdx) else CallLog.Calls.INCOMING_TYPE
                    val callType = when (sysType) {
                        CallLog.Calls.OUTGOING_TYPE -> CallType.OUTGOING
                        CallLog.Calls.MISSED_TYPE, CallLog.Calls.REJECTED_TYPE -> CallType.MISSED
                        CallLog.Calls.BLOCKED_TYPE -> CallType.BLOCKED
                        else -> CallType.INCOMING
                    }
                    val ts = if (dateIdx >= 0) cursor.getLong(dateIdx) else System.currentTimeMillis()
                    val dur = if (durIdx >= 0) cursor.getInt(durIdx) else 0
                    result.add(
                        CallLogItem(
                            id = 2_000_000L + id,
                            name = name,
                            phone = num.ifBlank { "Hidden" },
                            callType = callType,
                            spamCategory = if (num.isBlank()) SpamCategory.HIDDEN else SpamCategory.NONE,
                            timestamp = ts,
                            durationSec = dur,
                            avatarColorIndex = (name.hashCode() and 0x7FFFFFFF) % 6,
                            isFromDevice = true
                        )
                    )
                }
            }
        }
        result
    }

    suspend fun insertDeviceContact(context: Context, name: String, phone: String): Boolean =
        withContext(Dispatchers.IO) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CONTACTS)
                != PackageManager.PERMISSION_GRANTED
            ) return@withContext false

            runCatching {
                val ops = arrayListOf(
                    ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
                        .withValue(ContactsContract.RawContacts.ACCOUNT_TYPE, null)
                        .withValue(ContactsContract.RawContacts.ACCOUNT_NAME, null)
                        .build(),
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                        .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                        .withValue(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE)
                        .withValue(ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME, name)
                        .build(),
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                        .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                        .withValue(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE)
                        .withValue(ContactsContract.CommonDataKinds.Phone.NUMBER, phone)
                        .withValue(ContactsContract.CommonDataKinds.Phone.TYPE, ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE)
                        .build()
                )
                context.contentResolver.applyBatch(ContactsContract.AUTHORITY, ops)
                true
            }.getOrDefault(false)
        }

    suspend fun blinkTorch(context: Context, pulses: Int = 3) = withContext(Dispatchers.IO) {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return@withContext
        runCatching {
            val flashCamId = cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return@withContext
            repeat(pulses) {
                cm.setTorchMode(flashCamId, true)
                delay(180L)
                cm.setTorchMode(flashCamId, false)
                delay(180L)
            }
        }
    }
}

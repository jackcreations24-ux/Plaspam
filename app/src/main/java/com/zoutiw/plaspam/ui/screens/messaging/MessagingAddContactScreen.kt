package com.zoutiw.plaspam.ui.screens

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.util.ContactsPermissionStatus
import com.zoutiw.plaspam.util.DetectedDeviceContact
import com.zoutiw.plaspam.util.NativeAndroidContactsHelper
import com.zoutiw.plaspam.util.RuntimePermissionUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class NewContactSavePayload(
    val firstName: String,
    val lastName: String,
    val username: String,
    val phoneNumber: String = "",
    val bio: String = "Kontak Plaspam",
    val avatarUrl: String = "",
    val saveToNativeAndroidContacts: Boolean = false
)

@Composable
fun AddContactScreen(
    onBack: () -> Unit,
    onContactSaved: (User) -> Unit = {},
    onSaveCloudContact: (NewContactSavePayload, (Boolean, String) -> Unit) -> Unit = { payload, done ->
        val fullName = "${payload.firstName} ${payload.lastName}".trim()
        val handle = payload.username.trim().removePrefix("@").ifBlank {
            fullName.lowercase().replace(Regex("[^a-z0-9._]"), "").ifBlank { "kontak" }
        }
        onContactSaved(
            User(
                id = "user_${System.currentTimeMillis()}",
                name = fullName,
                username = handle,
                avatarUrl = payload.avatarUrl,
                bio = payload.bio.ifBlank { "Kontak Plaspam" }
            )
        )
        done(true, "Kontak la anrejistre!")
    },
    onMatchDeviceContacts: (suspend (List<DetectedDeviceContact>) -> List<DetectedDeviceContact>)? = null,
    initialDetectedContacts: List<DetectedDeviceContact> = emptyList(),
    autoRequestContactsPermission: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isDark = LocalIsDarkTheme.current
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var selectedPhone by remember { mutableStateOf("") }
    var selectedAvatarUrl by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val permissionVerification by NativeAndroidContactsHelper.permissionVerificationState.collectAsState()
    var hasContactsPermission by remember {
        mutableStateOf(NativeAndroidContactsHelper.hasReadContactsPermission(context))
    }
    var permissionRequestedOnce by remember { mutableStateOf(false) }
    var permissionDenied by remember { mutableStateOf(false) }
    var isDetectingContacts by remember { mutableStateOf(false) }
    var detectedContacts by remember(initialDetectedContacts) {
        mutableStateOf(initialDetectedContacts)
    }

    val readContactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val effectiveStatus = NativeAndroidContactsHelper.recordReadContactsPermissionOutcome(
            context = context,
            granted = granted,
            hasPromptedBefore = true
        )
        val isNowGranted = effectiveStatus == ContactsPermissionStatus.GRANTED
        hasContactsPermission = isNowGranted
        permissionDenied = !isNowGranted
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val synced = NativeAndroidContactsHelper.syncCurrentReadContactsPermissionState(context)
                if (synced == ContactsPermissionStatus.GRANTED) {
                    hasContactsPermission = true
                    permissionDenied = false
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(autoRequestContactsPermission) {
        val currentlyGranted = NativeAndroidContactsHelper.hasReadContactsPermission(context)
        hasContactsPermission = currentlyGranted
        if (currentlyGranted) {
            NativeAndroidContactsHelper.syncCurrentReadContactsPermissionState(context)
            permissionDenied = false
        } else if (autoRequestContactsPermission && !permissionRequestedOnce) {
            permissionRequestedOnce = true
            NativeAndroidContactsHelper.markReadContactsPermissionRequested()
            runCatching {
                readContactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
            }.onFailure {
                NativeAndroidContactsHelper.recordReadContactsPermissionOutcome(
                    context = context,
                    granted = false,
                    hasPromptedBefore = false
                )
                permissionDenied = true
            }
        }
    }

    LaunchedEffect(permissionVerification.status) {
        if (permissionVerification.status == ContactsPermissionStatus.GRANTED) {
            hasContactsPermission = true
            permissionDenied = false
        }
    }

    LaunchedEffect(hasContactsPermission) {
        if (hasContactsPermission) {
            isDetectingContacts = true
            val scanned = withContext(Dispatchers.IO) {
                NativeAndroidContactsHelper.scanDeviceContacts(context)
            }
            val enriched = if (onMatchDeviceContacts != null && scanned.isNotEmpty()) {
                runCatching { onMatchDeviceContacts(scanned) }.getOrDefault(scanned)
            } else {
                scanned
            }
            if (enriched.isNotEmpty() || initialDetectedContacts.isEmpty()) {
                detectedContacts = enriched
            }
            isDetectingContacts = false
        }
    }

    BackHandler(onBack = onBack)

    val normalizedUsername = remember(username) {
        username.trim()
            .removePrefix("@")
            .lowercase()
            .replace(Regex("[^a-z0-9._]"), "")
            .take(80)
    }
    val hasUsernameError = username.isNotBlank() && normalizedUsername.length < 2
    val canSubmit = normalizedUsername.length >= 2 && firstName.trim().isNotBlank() && !isSaving

    val filterTerms = remember(firstName, lastName, username) {
        listOf(firstName.trim(), lastName.trim(), username.trim().removePrefix("@"))
            .filter { it.isNotBlank() }
    }
    val visibleDetectedContacts = remember(detectedContacts, filterTerms) {
        if (filterTerms.isEmpty()) {
            detectedContacts.take(25)
        } else {
            val matched = detectedContacts.filter { c ->
                filterTerms.any { term ->
                    c.displayName.contains(term, ignoreCase = true) ||
                        c.firstName.contains(term, ignoreCase = true) ||
                        c.lastName.contains(term, ignoreCase = true) ||
                        (c.matchedPlaspamUsername?.contains(term, ignoreCase = true) == true) ||
                        c.suggestedUsername.contains(term, ignoreCase = true)
                }
            }
            (matched.ifEmpty { detectedContacts }).take(25)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("add_contact_back_btn")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Retounen",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "Anrejistre Nouvo Kontak",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        if (!canSubmit) return@Button
                        isSaving = true
                        errorMessage = null
                        val payload = NewContactSavePayload(
                            firstName = firstName.trim(),
                            lastName = lastName.trim(),
                            username = normalizedUsername,
                            phoneNumber = selectedPhone.trim(),
                            bio = "Kontak Plaspam",
                            avatarUrl = selectedAvatarUrl,
                            saveToNativeAndroidContacts = false
                        )
                        onSaveCloudContact(payload) { ok, feedback ->
                            isSaving = false
                            if (ok) {
                                Toast.makeText(context, feedback, Toast.LENGTH_SHORT).show()
                                onBack()
                            } else {
                                errorMessage = feedback
                            }
                        }
                    },
                    enabled = canSubmit,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("add_contact_save_btn")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Anrejistre", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            OutlinedTextField(
                value = firstName,
                onValueChange = {
                    firstName = it
                    errorMessage = null
                },
                label = { Text("Prenon *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_contact_first_name_input")
            )

            OutlinedTextField(
                value = lastName,
                onValueChange = {
                    lastName = it
                    errorMessage = null
                },
                label = { Text("Non") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_contact_last_name_input")
            )

            OutlinedTextField(
                value = username,
                onValueChange = {
                    username = it.replace(" ", "")
                    errorMessage = null
                },
                label = { Text("Username *") },
                placeholder = { Text("egz: jhon_peterson") },
                prefix = {
                    Text(
                        text = "@",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                isError = hasUsernameError,
                supportingText = if (hasUsernameError) {
                    {
                        Text(
                            text = "Antre omwen 2 karaktè valid (lèt, chif, pwen oswa _).",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                } else {
                    null
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_contact_username_input")
            )

            AnimatedVisibility(visible = isDetectingContacts) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Ap detekte kontak yo...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AddContactDetectedContactsSection(
                visibleDetectedContacts = visibleDetectedContacts,
                isDark = isDark,
                onSelectDetected = { detected, displayHandle ->
                    firstName = detected.firstName
                    lastName = detected.lastName
                    username = displayHandle
                    selectedPhone = detected.normalizedE164.ifBlank { detected.phoneNumber }
                    selectedAvatarUrl = detected.matchedPlaspamAvatarUrl.orEmpty()
                    errorMessage = null
                }
            )

            val isDeniedState = (permissionDenied ||
                permissionVerification.status == ContactsPermissionStatus.DENIED_RETRYABLE ||
                permissionVerification.status == ContactsPermissionStatus.DENIED_PERMANENTLY) &&
                !hasContactsPermission

            if (isDeniedState && visibleDetectedContacts.isEmpty()) {
                val isPermanent = permissionVerification.status == ContactsPermissionStatus.DENIED_PERMANENTLY
                Surface(
                    onClick = {
                        if (isPermanent) {
                            RuntimePermissionUtils.openAppPermissionSettings(context)
                        } else {
                            NativeAndroidContactsHelper.markReadContactsPermissionRequested()
                            runCatching {
                                readContactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("add_contact_retry_permission_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContactPhone,
                            contentDescription = "Pèmisyon kontak",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isPermanent) {
                                "Aksè kontak refize • Peze pou otorize nan Paramèt"
                            } else {
                                "Aksè kontak refize • Peze pou re-eseye"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }

    if (permissionVerification.showDeniedModalDialog && !hasContactsPermission) {
        val isPermanentlyDenied = permissionVerification.status == ContactsPermissionStatus.DENIED_PERMANENTLY
        ReadContactsDeniedDialog(
            isPermanentlyDenied = isPermanentlyDenied,
            onPrimaryAction = {
                if (isPermanentlyDenied) {
                    NativeAndroidContactsHelper.dismissDeniedPermissionDialog()
                    RuntimePermissionUtils.openAppPermissionSettings(context)
                } else {
                    NativeAndroidContactsHelper.markReadContactsPermissionRequested()
                    runCatching {
                        readContactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                    }
                }
            },
            onDismiss = { NativeAndroidContactsHelper.dismissDeniedPermissionDialog() }
        )
    }
}

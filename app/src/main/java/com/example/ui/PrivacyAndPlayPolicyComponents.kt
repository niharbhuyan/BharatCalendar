package com.example.ui

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ads.BharatAdsManager
import com.example.ads.PlayPolicyComplianceConfig

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PlayPolicyAndAdMobUrlsCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val hostActivity = remember(context) { unwrapPolicyHostActivity(context) }

    var customDomainInput by rememberSaveable {
        mutableStateOf(PlayPolicyComplianceConfig.DEFAULT_HOSTING_BASE_URL)
    }
    var showPolicySheet by rememberSaveable { mutableStateOf(false) }

    val urls = remember(customDomainInput) {
        PlayPolicyComplianceConfig.generateUrls(customDomainInput)
    }
    val domainCheck = remember(customDomainInput) {
        PlayPolicyComplianceConfig.checkDeveloperWebsiteForAdMob(customDomainInput)
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("play_policy_admob_urls_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Policy,
                        contentDescription = "Google Play Privacy Policy and AdMob URLs",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Play Policy & AdMob URLs",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "HTTPS URLs for Play Console, Data Safety & AdMob (requires deploying public/)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PolicyBadgeChip("AD_ID Declared")
                PolicyBadgeChip("UMP Consent Active")
                PolicyBadgeChip("Zero Broad Storage")
                PolicyBadgeChip("Pacing Caps Active")
            }

            OutlinedTextField(
                value = customDomainInput,
                onValueChange = { customDomainInput = it },
                label = { Text("Developer Hosting Domain (HTTPS)") },
                placeholder = { Text(PlayPolicyComplianceConfig.DEFAULT_HOSTING_BASE_URL) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = null
                    )
                },
                trailingIcon = {
                    if (customDomainInput != PlayPolicyComplianceConfig.DEFAULT_HOSTING_BASE_URL) {
                        IconButton(
                            onClick = {
                                customDomainInput = PlayPolicyComplianceConfig.DEFAULT_HOSTING_BASE_URL
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("reset_play_policy_domain_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = "Reset hosting domain to default"
                            )
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("play_policy_domain_input")
            )

            domainCheck.warningMessage?.let { warning ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admob_domain_warning_banner")
                ) {
                    Text(
                        text = warning,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GeneratedUrlRow(
                    title = "Privacy Policy URL (Play Store Listing)",
                    url = urls.privacyPolicyUrl,
                    copyTag = "copy_privacy_policy_url_button",
                    openTag = "open_privacy_policy_url_button",
                    onCopy = { copyTextWithToast(context, "Privacy Policy URL", urls.privacyPolicyUrl) },
                    onOpen = { openUriSafely(context, uriHandler, urls.privacyPolicyUrl) }
                )

                GeneratedUrlRow(
                    title = "AdMob app-ads.txt URL",
                    url = urls.adMobAppAdsTxtUrl,
                    copyTag = "copy_app_ads_url_button",
                    openTag = "open_app_ads_url_button",
                    onCopy = { copyTextWithToast(context, "AdMob app-ads.txt URL", urls.adMobAppAdsTxtUrl) },
                    onOpen = { openUriSafely(context, uriHandler, urls.adMobAppAdsTxtUrl) }
                )

                GeneratedUrlRow(
                    title = "Developer Website URL (Play Store)",
                    url = urls.developerWebsiteUrl,
                    copyTag = "copy_developer_website_url_button",
                    openTag = "open_developer_website_url_button",
                    onCopy = { copyTextWithToast(context, "Developer Website URL", urls.developerWebsiteUrl) },
                    onOpen = { openUriSafely(context, uriHandler, urls.developerWebsiteUrl) }
                )

                GeneratedUrlRow(
                    title = "Data Deletion Request URL (Data Safety)",
                    url = urls.dataDeletionUrl,
                    copyTag = "copy_data_deletion_url_button",
                    openTag = "open_data_deletion_url_button",
                    onCopy = { copyTextWithToast(context, "Data Deletion URL", urls.dataDeletionUrl) },
                    onOpen = { openUriSafely(context, uriHandler, urls.dataDeletionUrl) }
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = { customDomainInput = PlayPolicyComplianceConfig.DEFAULT_GITHUB_PAGES_URL },
                    label = { Text("GitHub Pages Site") },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("use_github_pages_domain_chip")
                )
                AssistChip(
                    onClick = { customDomainInput = PlayPolicyComplianceConfig.DEFAULT_HOSTING_BASE_URL },
                    label = { Text("Firebase Hosting") },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("use_firebase_hosting_domain_chip")
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "GitHub Pages site ready in docs/ (index.html, privacy-policy.html, app-ads.txt) plus .github/workflows/pages.yml. Push to a <username>.github.io GitHub repo and enable Settings -> Pages -> Deploy from main (/docs) or GitHub Actions, or deploy public/ via `firebase deploy --only hosting --project gen-lang-client-0354340513`.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = {
                            copyTextWithToast(
                                context,
                                "Firebase Hosting command",
                                "firebase deploy --only hosting --project gen-lang-client-0354340513"
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("copy_firebase_hosting_cmd_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Copy Hosting Deploy Command")
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showPolicySheet = true },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("open_in_app_privacy_policy_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Policy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Read Full Privacy Policy")
                }

                OutlinedButton(
                    onClick = {
                        val activity = hostActivity
                        if (activity == null) {
                            Toast.makeText(
                                context,
                                "Unable to open consent form right now.",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            BharatAdsManager.showPrivacyOptionsForm(activity) { message ->
                                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("play_policy_manage_consent_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PrivacyTip,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Ad Privacy Options")
                }
            }
        }
    }

    if (showPolicySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showPolicySheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Bharat Calendar Privacy Policy",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Effective ${PlayPolicyComplianceConfig.EFFECTIVE_DATE} · ${PlayPolicyComplianceConfig.PACKAGE_NAME}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(
                        onClick = { showPolicySheet = false },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Close")
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 440.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = PlayPolicyComplianceConfig.policySections,
                        key = { it.title }
                    ) { section ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = section.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = section.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            val summary = buildString {
                                appendLine("Privacy Policy: ${urls.privacyPolicyUrl}")
                                appendLine("Data Deletion: ${urls.dataDeletionUrl}")
                                appendLine("Developer Site: ${urls.developerWebsiteUrl}")
                                append("app-ads.txt: ${urls.adMobAppAdsTxtUrl}")
                            }
                            copyTextWithToast(context, "All Play & AdMob URLs", summary)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("copy_all_policy_urls_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Copy All URLs")
                    }

                    OutlinedButton(
                        onClick = {
                            val fullPolicyText = buildString {
                                appendLine("${PlayPolicyComplianceConfig.APP_NAME} Privacy Policy")
                                appendLine("Package: ${PlayPolicyComplianceConfig.PACKAGE_NAME}")
                                appendLine("Effective Date: ${PlayPolicyComplianceConfig.EFFECTIVE_DATE}")
                                appendLine("Contact: ${PlayPolicyComplianceConfig.DEVELOPER_EMAIL}")
                                appendLine()
                                PlayPolicyComplianceConfig.policySections.forEach { section ->
                                    appendLine(section.title)
                                    appendLine(section.body)
                                    appendLine()
                                }
                            }.trim()
                            copyTextWithToast(context, "Full Privacy Policy text", fullPolicyText)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("copy_full_privacy_policy_text_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Copy Policy Text")
                    }
                }
            }
        }
    }
}

@Composable
private fun PolicyBadgeChip(label: String) {
    AssistChip(
        onClick = {},
        enabled = false,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    )
}

@Composable
private fun GeneratedUrlRow(
    title: String,
    url: String,
    copyTag: String,
    openTag: String,
    onCopy: () -> Unit,
    onOpen: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = url,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onCopy,
                modifier = Modifier
                    .size(48.dp)
                    .testTag(copyTag)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Copy $title"
                )
            }
            IconButton(
                onClick = onOpen,
                modifier = Modifier
                    .size(48.dp)
                    .testTag(openTag)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = "Open $title"
                )
            }
        }
    }
}

private fun copyTextWithToast(context: Context, label: String, value: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, value))
    Toast.makeText(context, "Copied $label", Toast.LENGTH_SHORT).show()
}

private fun openUriSafely(
    context: Context,
    uriHandler: androidx.compose.ui.platform.UriHandler,
    url: String
) {
    runCatching {
        uriHandler.openUri(url)
    }.onFailure {
        Toast.makeText(context, "No browser available to open URL", Toast.LENGTH_SHORT).show()
    }
}

private tailrec fun unwrapPolicyHostActivity(context: Context): Activity? {
    return when (context) {
        is Activity -> context
        is ContextWrapper -> unwrapPolicyHostActivity(context.baseContext)
        else -> null
    }
}

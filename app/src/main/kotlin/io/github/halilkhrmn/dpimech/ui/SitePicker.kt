package io.github.halilkhrmn.dpimech.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.collectAsState
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.halilkhrmn.dpimech.R
import io.github.halilkhrmn.dpimech.core.DomainPack

/**
 * The ready-made sites as one summary row; tapping it opens a bottom sheet with a searchable
 * multi-select list of every pack. Each row says on the right whether the pack also covers an
 * Android app ("App + site") or only a web site. Used by the profile editor, the wizard and the
 * Strategy Lab, so the long pack list never fills those screens.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SitePicker(
    selected: List<String>,
    onChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    val language = LocalConfiguration.current.locales[0].language
    // Read so the row follows changes to the user's own sites (#52).
    val own by io.github.halilkhrmn.dpimech.data.OwnSites.flow.collectAsState()
    val chosen = remember(own, selected) { DomainPack.ALL.filter { it.id in selected } }
    val resources = LocalResources.current
    Card(modifier.fillMaxWidth()) {
        ListItem(
            headlineContent = {
                Text(
                    chosen.joinToString(", ") { it.displayName(language) }
                        .ifEmpty { stringResource(R.string.site_picker_none) },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            supportingContent = {
                Text(
                    if (chosen.isEmpty()) stringResource(R.string.site_picker_tap)
                    else resources.getQuantityString(R.plurals.site_picker_count, chosen.size, chosen.size),
                )
            },
            trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null) },
            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            modifier = Modifier.clickable(enabled = enabled, role = Role.Button) { open = true },
        )
    }
    if (open) {
        SitePickerSheet(selected, onDone = { onChange(it); open = false }, onDismiss = { open = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SitePickerSheet(initial: List<String>, onDone: (List<String>) -> Unit, onDismiss: () -> Unit) {
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var picked by remember { mutableStateOf(initial) }
    var query by rememberSaveable { mutableStateOf("") }
    val own by io.github.halilkhrmn.dpimech.data.OwnSites.flow.collectAsState()
    /** null: no dialog; an empty site: a new one; otherwise the site being edited. */
    var editing by remember { mutableStateOf<io.github.halilkhrmn.dpimech.core.OwnSite?>(null) }
    val language = LocalConfiguration.current.locales[0].language
    val resources = LocalResources.current
    val q = query.trim().lowercase()
    // The user's own sites first, so they are found at once (#52).
    val shown = remember(own) { DomainPack.OWN + DomainPack.ALL.filterNot { io.github.halilkhrmn.dpimech.core.OwnSite.isOwn(it.id) } }.filter { p ->
        q.isEmpty() || p.displayName(language).lowercase().contains(q) || p.name.lowercase().contains(q) ||
            p.domains.any { it.contains(q) }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheet) {
        Column(Modifier.navigationBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.site_picker_title), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                Text(
                    resources.getQuantityString(R.plurals.site_picker_selected, picked.size, picked.size),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                placeholder = { Text(stringResource(R.string.site_picker_search)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            )
            androidx.compose.material3.TextButton(
                onClick = { editing = io.github.halilkhrmn.dpimech.core.OwnSite("", query.trim(), emptyList()) },
                modifier = Modifier.padding(horizontal = 12.dp),
            ) {
                Icon(Icons.Default.Add, null, Modifier.padding(end = 8.dp))
                Text(stringResource(R.string.own_site_add))
            }
            LazyColumn(Modifier.weight(1f, fill = false).heightIn(max = 520.dp)) {
                items(shown, key = { it.id }) { p ->
                    val on = p.id in picked
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .toggleable(value = on, role = Role.Checkbox) { picked = if (on) picked - p.id else picked + p.id }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // The row is the toggle; the box only shows its state.
                        Checkbox(checked = on, onCheckedChange = null, modifier = Modifier.padding(end = 12.dp))
                        Text(p.label(), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        val mine = own.find { it.id == p.id }
                        if (mine != null) {
                            IconButton(onClick = { editing = mine }) { Icon(Icons.Default.Edit, stringResource(R.string.own_site_edit, p.name)) }
                        }
                        // Fixed width, aligned to the end: the labels line up in every row.
                        Text(
                            stringResource(
                                when {
                                    mine != null -> R.string.site_kind_own
                                    p.packages.isNotEmpty() -> R.string.site_kind_app
                                    else -> R.string.site_kind_web
                                },
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(112.dp),
                        )
                    }
                }
                if (shown.isEmpty()) {
                    item {
                        Text(
                            stringResource(R.string.site_picker_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(20.dp),
                        )
                    }
                }

            }
            HorizontalDivider()
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { picked = emptyList() }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.site_picker_clear))
                }
                Button(onClick = { onDone(DomainPack.ALL.map { it.id }.filter { it in picked }) }, modifier = Modifier.weight(2f)) {
                    Text(stringResource(R.string.done))
                }
            }
            Spacer(Modifier.padding(bottom = 4.dp))
        }
    }
    editing?.let { site ->
        OwnSiteDialog(
            site = site,
            onSave = { saved ->
                io.github.halilkhrmn.dpimech.data.OwnSites.save(saved)
                // A new site is ticked at once.
                if (site.id.isEmpty()) picked = picked + saved.id
                editing = null
            },
            onDelete = if (site.id.isEmpty()) null else {
                {
                    io.github.halilkhrmn.dpimech.data.OwnSites.remove(site.id)
                    picked = picked - site.id
                    editing = null
                }
            },
            onDismiss = { editing = null },
        )
    }
}

/** A name and the domains of one of the user's own sites (#52): add, change or delete. */
@Composable
internal fun OwnSiteDialog(
    site: io.github.halilkhrmn.dpimech.core.OwnSite,
    onSave: (io.github.halilkhrmn.dpimech.core.OwnSite) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(site.name) }
    var domains by rememberSaveable { mutableStateOf(site.domains.joinToString("\n")) }
    val made = if (site.id.isEmpty()) io.github.halilkhrmn.dpimech.core.OwnSite.create(name, domains)
    else io.github.halilkhrmn.dpimech.core.OwnSite.create(name, domains, id = site.id)
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (site.id.isEmpty()) R.string.own_site_add else R.string.own_site_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text(stringResource(R.string.own_site_name)) },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = domains, onValueChange = { domains = it },
                    label = { Text(stringResource(R.string.own_site_domains)) },
                    supportingText = { Text(stringResource(R.string.own_site_domains_hint)) },
                    minLines = 3,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Uri,
                        autoCorrectEnabled = false,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(enabled = made != null, onClick = { made?.let(onSave) }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = {
            Row {
                onDelete?.let { del ->
                    androidx.compose.material3.TextButton(onClick = del) { Text(stringResource(R.string.own_site_delete)) }
                }
                androidx.compose.material3.TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
            }
        },
    )
}

/*
 * Copyright 2021 Patrick Goldinger
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.patrickgold.jetpref.datastore.ui

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalViewConfiguration
import dev.patrickgold.jetpref.datastore.model.PreferenceData
import dev.patrickgold.jetpref.datastore.model.PreferenceDataEvaluator
import dev.patrickgold.jetpref.datastore.model.collectAsState
import kotlinx.coroutines.launch

/**
 * Material switch preference which provides a list item with a trailing switch.
 *
 * @param pref The boolean preference data entry from the datastore.
 * @param modifier Modifier to be applied to the underlying list item.
 * @param shapes Optional [ListItemShapes] for the list item.
 * @param icon The [ImageVector] of the list entry.
 * @param iconSpaceReserved Whether the icon space should be reserved.
 * @param title The title of this preference.
 * @param summary The summary shown as secondary text.
 * @param summaryOn Summary when state is `true`.
 * @param summaryOff Summary when state is `false`.
 * @param showSwitchIcons Whether to show check/cross icons on the switch thumb.
 * @param enabledIf Evaluator for dynamic enabled state.
 * @param visibleIf Evaluator for dynamic visible state.
 *
 * @since 0.1.0
 */
@Composable
fun SwitchPreference(
    pref: PreferenceData<Boolean>,
    modifier: Modifier = Modifier,
    shapes: ListItemShapes? = null,
    icon: ImageVector? = null,
    iconSpaceReserved: Boolean = LocalIconSpaceReserved.current,
    title: String,
    summary: String? = null,
    summaryOn: String? = null,
    summaryOff: String? = null,
    showSwitchIcons: Boolean = LocalShowSwitchIcons.current,
    enabledIf: PreferenceDataEvaluator = { true },
    visibleIf: PreferenceDataEvaluator = { true },
) {
    val scope = rememberCoroutineScope()
    val prefValue by pref.collectAsState()

    Preference(
        onClick = {
            scope.launch { pref.set(!prefValue) }
        },
        modifier = modifier,
        shapes = shapes,
        icon = icon,
        iconSpaceReserved = iconSpaceReserved,
        title = title,
        summary = when {
            prefValue && summaryOn != null -> summaryOn
            !prefValue && summaryOff != null -> summaryOff
            summary != null -> summary
            else -> null
        },
        trailing = {
            Switch(
                modifier = Modifier.size(
                    LocalViewConfiguration.current.minimumTouchTargetSize
                ),
                checked = prefValue,
                onCheckedChange = null,
                enabled = LocalIsPrefEnabled.current,
                thumbContent = if (showSwitchIcons) {
                    {
                        Icon(
                            imageVector = if (prefValue)
                                Icons.Filled.Check
                            else Icons.Filled.Close,
                            contentDescription = null,
                            modifier = Modifier.size(
                                SwitchDefaults.IconSize
                            ),
                        )
                    }
                } else {
                    null
                },
            )
        },
        enabledIf = enabledIf,
        visibleIf = visibleIf,
    )
}

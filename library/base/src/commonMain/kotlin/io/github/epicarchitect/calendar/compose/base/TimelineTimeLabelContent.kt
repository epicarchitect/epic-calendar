package io.github.epicarchitect.calendar.compose.base

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import kotlinx.datetime.LocalTime

typealias TimelineTimeLabelContent = @Composable BoxScope.(LocalTime) -> Unit

package io.github.epicarchitect.calendar.compose.material3

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.datetime.LocalDateTime

@Immutable
data class TimeSelectionSpan(
    val startMinute: Int,
    val endMinute: Int,
)

@Immutable
data class TimeSelection(
    val start: LocalDateTime,
    val endExclusive: LocalDateTime,
) {
    init {
        require(endExclusive > start) {
            "time selection endExclusive must be after start"
        }
    }
}

@Stable
class TimeSelectionState(
    initialSelection: TimeSelection?,
    val snapMinutes: Int,
) {
    constructor(snapMinutes: Int) : this(
        initialSelection = null,
        snapMinutes = snapMinutes,
    )

    init {
        require(snapMinutes > 0) {
            "snapMinutes must be > 0"
        }
    }

    var selection: TimeSelection? by mutableStateOf(initialSelection)
        private set

    fun setSelection(
        start: LocalDateTime,
        endExclusive: LocalDateTime,
    ) {
        selection = TimeSelection(
            start = start,
            endExclusive = endExclusive,
        )
    }

    fun clear() {
        selection = null
    }
}

@Composable
fun rememberTimeSelectionState(
    initialSelection: TimeSelection? = null,
    snapMinutes: Int = DefaultTimeSelectionSnapMinutes,
): TimeSelectionState = rememberSaveable(saver = TimeSelectionStateSaver) {
    TimeSelectionState(
        initialSelection = initialSelection,
        snapMinutes = snapMinutes,
    )
}

internal val TimeSelectionStateSaver = listSaver<TimeSelectionState, String>(
    save = { state ->
        val selection = state.selection
        listOf(
            state.snapMinutes.toString(),
            selection?.start?.toString().orEmpty(),
            selection?.endExclusive?.toString().orEmpty(),
        )
    },
    restore = { saved ->
        val snapMinutes = saved.getOrNull(0)
            ?.toIntOrNull()
            ?.takeIf { it > 0 }
            ?: return@listSaver null
        val start = saved.getOrNull(1)?.toLocalDateTimeOrNull()
        val end = saved.getOrNull(2)?.toLocalDateTimeOrNull()
        val selection = if (start != null && end != null && end > start) {
            TimeSelection(
                start = start,
                endExclusive = end,
            )
        } else {
            null
        }
        TimeSelectionState(
            initialSelection = selection,
            snapMinutes = snapMinutes,
        )
    },
)

private fun String.toLocalDateTimeOrNull(): LocalDateTime? = if (isEmpty()) {
    null
} else {
    try {
        LocalDateTime.parse(this)
    } catch (_: IllegalArgumentException) {
        null
    }
}

private const val DefaultTimeSelectionSnapMinutes = 15

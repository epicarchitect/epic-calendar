package epicarchitect.calendar.base.compose.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import epicarchitect.calendar.base.toLocalDateTimeOrNull
import kotlinx.datetime.LocalDateTime

internal data class MinuteSpan(
    val start: Int,
    val end: Int,
)

@Immutable
data class BaseTimeSelection(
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
class BaseTimeSelectionState(
    initialSelection: BaseTimeSelection?,
    val snapMinutes: Int,
) {
    constructor() : this(
        initialSelection = null,
        snapMinutes = DefaultSnapMinutes,
    )

    constructor(snapMinutes: Int) : this(
        initialSelection = null,
        snapMinutes = snapMinutes,
    )

    init {
        require(snapMinutes > 0) {
            "snapMinutes must be > 0"
        }
    }

    var selection: BaseTimeSelection? by mutableStateOf(initialSelection)
        private set

    fun setSelection(
        start: LocalDateTime,
        endExclusive: LocalDateTime,
    ) {
        selection = BaseTimeSelection(
            start = start,
            endExclusive = endExclusive,
        )
    }

    fun clear() {
        selection = null
    }
}

@Composable
fun rememberBaseTimeSelectionState(
    initialSelection: BaseTimeSelection? = null,
    snapMinutes: Int = DefaultSnapMinutes,
): BaseTimeSelectionState = rememberSaveable(saver = BaseTimeSelectionStateSaver) {
    BaseTimeSelectionState(
        initialSelection = initialSelection,
        snapMinutes = snapMinutes,
    )
}

internal val BaseTimeSelectionStateSaver = listSaver<BaseTimeSelectionState, String>(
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
            ?: DefaultSnapMinutes
        val start = saved.getOrNull(1)?.toLocalDateTimeOrNull()
        val end = saved.getOrNull(2)?.toLocalDateTimeOrNull()
        val selection = if (start != null && end != null && end > start) {
            BaseTimeSelection(
                start = start,
                endExclusive = end,
            )
        } else {
            null
        }
        BaseTimeSelectionState(
            initialSelection = selection,
            snapMinutes = snapMinutes,
        )
    },
)

private const val DefaultSnapMinutes = 15

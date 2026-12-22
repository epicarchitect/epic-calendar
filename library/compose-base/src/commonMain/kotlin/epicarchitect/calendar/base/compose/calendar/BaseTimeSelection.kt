package epicarchitect.calendar.base.compose.calendar

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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

private const val DefaultSnapMinutes = 15

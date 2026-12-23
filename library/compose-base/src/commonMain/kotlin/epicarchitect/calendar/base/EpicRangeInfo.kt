package epicarchitect.calendar.base

internal data class EpicGridCoordinates(
    val x: Int,
    val y: Int,
)

internal data class EpicRangeInfo(
    val startCoordinates: EpicGridCoordinates,
    val endCoordinates: EpicGridCoordinates,
    val isStartInGrid: Boolean,
    val isEndInGrid: Boolean,
)

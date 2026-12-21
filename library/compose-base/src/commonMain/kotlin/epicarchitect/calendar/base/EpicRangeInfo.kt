package epicarchitect.calendar.base

data class EpicGridCoordinates(
    val x: Int,
    val y: Int,
)

data class EpicRangeInfo(
    val startCoordinates: EpicGridCoordinates,
    val endCoordinates: EpicGridCoordinates,
    val isStartInGrid: Boolean,
    val isEndInGrid: Boolean,
)

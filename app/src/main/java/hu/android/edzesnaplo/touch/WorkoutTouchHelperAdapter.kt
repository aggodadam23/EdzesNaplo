package hu.android.edzesnaplo.touch

interface WorkoutTouchHelperAdapter {
    fun onItemDismissed(position: Int)
    fun onItemMoved(fromPosition: Int, toPosition: Int)
}
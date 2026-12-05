package com.sparky.androidai

import androidx.annotation.StringRes
import java.util.Calendar

enum class DayTool(val day: Int, @StringRes val title: Int) {
    SamplingPlayground(3, R.string.sampling_playground),
    RoastMyCode(4, R.string.roast_my_code),
    MockInterviewer(5, R.string.mock_interviewer)
}

fun challengeDayOf(timeMillis: Long): Int =
    Calendar.getInstance().apply { timeInMillis = timeMillis }.get(Calendar.DAY_OF_MONTH)

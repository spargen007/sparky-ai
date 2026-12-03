package com.sparky.androidai

import java.util.Calendar

const val SAMPLING_PLAYGROUND_DAY = 3

fun challengeDayOf(timeMillis: Long): Int =
    Calendar.getInstance().apply { timeInMillis = timeMillis }.get(Calendar.DAY_OF_MONTH)

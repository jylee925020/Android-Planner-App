package com.example.plannerapp.ui

import java.time.format.DateTimeFormatter

internal val dateKeyFormatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
internal val displayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy년 M월 d일")
internal val dayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("E")
internal val monthDayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("M/d")

package org.example

import java.time.LocalDate
import java.time.format.DateTimeFormatter

fun LocalDate.formatShort(): String =
    this.format(DateTimeFormatter.ofPattern("MM dd"))
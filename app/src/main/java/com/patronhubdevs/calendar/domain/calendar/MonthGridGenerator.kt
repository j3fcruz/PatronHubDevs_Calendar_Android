package com.patronhubdevs.calendar.domain.calendar

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

object MonthGridGenerator {
    /**
     * Builds the weeks shown for [month].
     *
     * @param fixedSixWeeks when true the grid always has 6 rows, so the layout height never
     * changes while paging between months. When false only the rows needed are produced.
     */
    fun generate(
        month: YearMonth,
        today: LocalDate,
        firstDayOfWeek: DayOfWeek = DayOfWeek.SUNDAY,
        fixedSixWeeks: Boolean = true,
    ): MonthGrid {
        val first = month.atDay(1)
        val leading = Math.floorMod(first.dayOfWeek.value - firstDayOfWeek.value, 7)
        val gridStart = first.minusDays(leading.toLong())
        val rows = if (fixedSixWeeks) 6 else (leading + month.lengthOfMonth() + 6) / 7

        val weeks = (0 until rows).map { row ->
            (0 until 7).map { col ->
                val date = gridStart.plusDays((row * 7 + col).toLong())
                CalendarDay(
                    date = date,
                    isInCurrentMonth = YearMonth.from(date) == month,
                    isToday = date == today,
                )
            }
        }
        return MonthGrid(month, firstDayOfWeek, weeks)
    }

    /** Date span covered by the fixed six-week grids of [month] and its immediate neighbours. */
    fun rangeWithNeighbours(month: YearMonth, firstDayOfWeek: DayOfWeek): DateRange {
        val dummy = LocalDate.MIN
        val prev = generate(month.minusMonths(1), dummy, firstDayOfWeek)
        val next = generate(month.plusMonths(1), dummy, firstDayOfWeek)
        return DateRange(prev.firstDate, next.lastDate)
    }
}

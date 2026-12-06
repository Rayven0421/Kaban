package com.aetherbyte.kaban.fakes

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class FixedClock(
    date: LocalDate = LocalDate.of(2026, 11, 20),
    private val zone: ZoneId = ZoneId.of("Asia/Manila")
) : Clock() {

    private val fixedInstant = date.atStartOfDay(zone).toInstant()

    override fun getZone(): ZoneId = zone

    override fun withZone(zone: ZoneId?): Clock {
        return FixedClock(fixedInstant.atZone(zone ?: this.zone).toLocalDate(), zone ?: this.zone)
    }

    override fun instant(): Instant = fixedInstant
}

package xdm

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import xdm.app.AppConfig
import xdm.app.ScheduleDefaults
import java.io.File
import java.util.Calendar

class ScheduleDefaultsTest {

    @Test
    fun scheduleDefaultsRoundTripThroughBinaryConfig(@TempDir tempDir: File) {
        val cfg = AppConfig(tempDir.absolutePath)
        assertNull(cfg.scheduleDefaults)

        val expected = ScheduleDefaults(
            weekly = true,
            hour = 22,
            minute = 30,
            hasStopTime = true,
            stopHour = 6,
            stopMinute = 15,
            daysOfWeek = setOf(Calendar.MONDAY, Calendar.WEDNESDAY, Calendar.FRIDAY),
        )
        cfg.scheduleDefaults = expected
        cfg.tableHiddenColumns = "Date Added,Peers / Swarm"
        cfg.save()

        val loaded = AppConfig(tempDir.absolutePath)
        loaded.load()

        assertEquals(expected, loaded.scheduleDefaults)
        assertEquals("Date Added,Peers / Swarm", loaded.tableHiddenColumns, "tag 83 must remain independent from scheduleDefaults tag 99")
    }

    @Test
    fun scheduleDefaultsHandlesOneTimeWithoutStopTime(@TempDir tempDir: File) {
        val cfg = AppConfig(tempDir.absolutePath)
        val expected = ScheduleDefaults(
            weekly = false,
            hour = 9,
            minute = 5,
            hasStopTime = false,
            stopHour = 10,
            stopMinute = 0,
            daysOfWeek = emptySet(),
        )
        cfg.scheduleDefaults = expected
        cfg.save()

        val loaded = AppConfig(tempDir.absolutePath)
        loaded.load()
        assertNotNull(loaded.scheduleDefaults)
        assertEquals(expected, loaded.scheduleDefaults)
    }
}

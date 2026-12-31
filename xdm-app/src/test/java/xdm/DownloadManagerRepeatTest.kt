package xdm

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import xdm.app.AppContext
import xdm.app.DownloadScheduler
import xdm.app.ScheduleEntry
import xdm.app.ScheduleType
import xdm.core.downloaders.DownloadType
import xdm.manager.DbRecord
import xdm.manager.RecordStatus
import java.util.Calendar

class DownloadManagerRepeatTest : DownloadManagerTestBase() {

    @Test
    fun repeatScheduledDownloadResetsAndQueuesFinishedHttpDownload() {
        val task = httpTask(id = 200L).copy(fileName = "report (1).bin", requestedFileName = "report.bin")
        taskDB.saveHttpTask(task)
        appDB.add(
            DbRecord(
                id = 200L,
                size = 1024L,
                downloaded = 1024L,
                progress = 100,
                date = 1_000L,
                fileName = "report (1).bin",
                eta = 0L,
                speed = 0f,
                selected = false,
                status = RecordStatus.FINISHED,
                downloadType = DownloadType.Http,
                categoryId = null,
            )
        )

        config.maxParallelDownloads = 0
        dm.repeatScheduledDownload(200L)

        val updated = appDB.getById(200L)!!
        assertEquals(0, updated.progress)
        assertEquals(0L, updated.downloaded)
        assertEquals(RecordStatus.READY, updated.status)
        assertEquals("report.bin", updated.fileName)
        assertEquals(1, dm.queuePosition(200L))
    }

    @Test
    fun weeklySchedulerTickRepeatsFinishedHttpDownload() {
        val task = httpTask(id = 201L).copy(fileName = "daily.zip", requestedFileName = "daily.zip")
        taskDB.saveHttpTask(task)
        appDB.add(
            DbRecord(
                id = 201L,
                size = 2048L,
                downloaded = 2048L,
                progress = 100,
                date = 1_000L,
                fileName = "daily.zip",
                eta = 0L,
                speed = 0f,
                selected = false,
                status = RecordStatus.FINISHED,
                downloadType = DownloadType.Http,
                categoryId = null,
            )
        )

        config.maxParallelDownloads = 0
        val scheduler = DownloadScheduler(appDB, dir.absolutePath)
        AppContext.scheduler = scheduler

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 8)
            set(Calendar.MINUTE, 15)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        scheduler.addEntry(
            ScheduleEntry(
                downloadId = 201L,
                scheduleType = ScheduleType.WEEKLY,
                hour = 8,
                minute = 15,
                daysOfWeek = setOf(cal.get(Calendar.DAY_OF_WEEK)),
                epochMillis = -1L,
            )
        )

        scheduler.tick(cal.timeInMillis)

        val updated = appDB.getById(201L)!!
        assertEquals(RecordStatus.READY, updated.status)
        assertEquals(0, updated.progress)
        assertTrue(scheduler.contains(201L), "weekly entry must remain active after repeating")
    }
}

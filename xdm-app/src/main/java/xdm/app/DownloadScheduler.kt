package xdm.app

import xdm.core.downloaders.DownloadType
import xdm.core.util.AtomicIO
import xdm.core.util.Logger
import xdm.manager.RecordStatus
import java.util.Calendar
import java.util.Collections

enum class ScheduleType { ONE_TIME, WEEKLY }

data class ScheduleDefaults(
    val weekly: Boolean,
    val hour: Int,
    val minute: Int,
    val hasStopTime: Boolean,
    val stopHour: Int,
    val stopMinute: Int,
    val daysOfWeek: Set<Int>,
)

data class ScheduleEntry(
    val downloadId: Long,
    val scheduleType: ScheduleType,
    val hour: Int,
    val minute: Int,
    val daysOfWeek: Set<Int>, // Calendar constants (MONDAY–SUNDAY) for WEEKLY; empty for ONE_TIME
    val epochMillis: Long,    // target epoch millis for ONE_TIME; -1 for WEEKLY
    val hasStopTime: Boolean = false,  // when set, the download is paused again at the stop time
    val stopHour: Int = 0,             // WEEKLY stop time; unused for ONE_TIME
    val stopMinute: Int = 0,           // WEEKLY stop time; unused for ONE_TIME
    val stopEpochMillis: Long = -1L,   // ONE_TIME stop instant; -1 for WEEKLY
)

class DownloadScheduler(private val appDB: AppDB, private val configDir: String) {

    private val scheduleFileName = "schedule.dat"
    private val entries = Collections.synchronizedSet(mutableSetOf<ScheduleEntry>())

    @Volatile
    private var running = false
    val isRunning: Boolean get() = running
    private var thread: Thread? = null

    init {
        loadEntries()
    }

    @Synchronized
    fun start() {
        if (running) return
        Logger.info("Starting scheduler")
        running = true
        thread = Thread {
            while (running) {
                val now = System.currentTimeMillis()
                val msUntilNextMinute = 60_000 - (now % 60_000)
                try {
                    Thread.sleep(msUntilNextMinute)
                } catch (e: InterruptedException) {
                    break
                }
                if (running) tick()
            }
        }.also {
            it.isDaemon = true
            it.name = "DownloadScheduler"
            it.start()
        }
    }

    @Synchronized
    fun stop() {
        running = false
        thread?.interrupt()
    }

    fun contains(id: Long): Boolean = synchronized(entries) {
        entries.any { it.downloadId == id }
    }

    fun addEntry(entry: ScheduleEntry) {
        synchronized(entries) {
            entries.add(entry)
            saveEntries()
        }
    }

    fun removeEntry(downloadId: Long) {
        synchronized(entries) {
            entries.removeIf { it.downloadId == downloadId }
            saveEntries()
        }
    }

    fun getEntryFor(downloadId: Long): ScheduleEntry? = synchronized(entries) {
        entries.find { it.downloadId == downloadId }
    }

    internal fun tick(nowMillis: Long = System.currentTimeMillis()) {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val nowHour = cal.get(Calendar.HOUR_OF_DAY)
        val nowMinute = cal.get(Calendar.MINUTE)
        val nowDay = cal.get(Calendar.DAY_OF_WEEK)
        val nowMinuteBucket = nowMillis / 60_000

        val toRemove = mutableListOf<ScheduleEntry>()

        synchronized(entries) {
            for (entry in entries) {
                val startMatches = when (entry.scheduleType) {
                    ScheduleType.ONE_TIME -> entry.epochMillis / 60_000 == nowMinuteBucket
                    ScheduleType.WEEKLY -> nowHour == entry.hour && nowMinute == entry.minute && nowDay in entry.daysOfWeek
                }

                val stopMatches = entry.hasStopTime && when (entry.scheduleType) {
                    ScheduleType.ONE_TIME -> entry.stopEpochMillis / 60_000 == nowMinuteBucket
                    ScheduleType.WEEKLY ->
                        nowHour == entry.stopHour && nowMinute == entry.stopMinute && stopDayMatches(entry, nowDay)
                }

                // A stop applies to a download that is still working, so it runs before (and
                // independently of) the "already running, skip" guard below.
                if (stopMatches) stopScheduledDownload(entry.downloadId)

                if (startMatches) {
                    val record = appDB.getById(entry.downloadId)
                    if (record != null &&
                        (record.status == RecordStatus.DOWNLOADING
                                || record.status == RecordStatus.ASSEMBLING
                                || record.status == RecordStatus.MOVING
                                || record.status == RecordStatus.READY)
                    ) {
                        Logger.info("Scheduler: download ${entry.downloadId} already running, skipping")
                    } else if (entry.scheduleType == ScheduleType.WEEKLY
                        && record?.status == RecordStatus.FINISHED
                        && record.downloadType == DownloadType.Http
                    ) {
                        repeatScheduledDownload(entry.downloadId)
                    } else {
                        triggerScheduledDownload(entry.downloadId)
                    }
                }

                // A one-time entry lives until its stop time has been handled, so a start does not
                // take the pending stop down with it.
                if (entry.scheduleType == ScheduleType.ONE_TIME) {
                    val stopPending = entry.hasStopTime && !stopMatches && nowMillis <= entry.stopEpochMillis
                    if ((startMatches || stopMatches) && !stopPending) toRemove.add(entry)
                }
            }
            if (entries.removeAll(toRemove)) {
                saveEntries()
            }
        }
    }

    /**
     * Whether today's tick is the one that should stop a weekly entry. A stop time at or before the
     * start time means the window runs past midnight, so the stop belongs to the day after the
     * scheduled one.
     */
    private fun stopDayMatches(entry: ScheduleEntry, nowDay: Int): Boolean {
        val wrapsMidnight = entry.stopHour * 60 + entry.stopMinute <= entry.hour * 60 + entry.minute
        if (!wrapsMidnight) return nowDay in entry.daysOfWeek
        val previousDay = if (nowDay == Calendar.SUNDAY) Calendar.SATURDAY else nowDay - 1
        return previousDay in entry.daysOfWeek
    }

    private fun repeatScheduledDownload(id: Long) {
        Logger.info("Scheduler: repeating finished weekly download id=$id")
        runCatching { AppContext.downloader.repeatScheduledDownload(id) }
    }

    private fun triggerScheduledDownload(id: Long) {
        Logger.info("Scheduler: starting download id=$id")
        val rec = appDB.getById(id)
        if (rec?.downloadType == DownloadType.Torrent) {
            runCatching { AppContext.torrentManager.getTask(id)?.resume() }
        } else if (rec?.downloadType == DownloadType.Plugin) {
            runCatching { xdm.app.plugins.PluginDownloadBridge.resumeTask(id) }
        } else {
            runCatching { AppContext.downloader.resumeDownload(id) }
        }
    }

    private fun stopScheduledDownload(id: Long) {
        Logger.info("Scheduler: stopping download id=$id")
        val rec = appDB.getById(id)
        if (rec?.downloadType == DownloadType.Torrent) {
            runCatching { AppContext.torrentManager.getTask(id)?.pause() }
        } else if (rec?.downloadType == DownloadType.Plugin) {
            runCatching { xdm.app.plugins.PluginDownloadBridge.pauseTask(id) }
        } else {
            runCatching { AppContext.downloader.stopDownload(id) }
        }
    }

    private fun saveEntries() = synchronized(entries) {
        AtomicIO.writeTransacted(scheduleFileName, configDir) { out ->
            out.writeInt(entries.size)
            for (e in entries) {
                out.writeLong(e.downloadId)
                out.writeUTF(e.scheduleType.name)
                out.writeInt(e.hour)
                out.writeInt(e.minute)
                out.writeInt(e.daysOfWeek.size)
                for (day in e.daysOfWeek) out.writeInt(day)
                out.writeLong(e.epochMillis)
                out.writeBoolean(e.hasStopTime)
                out.writeInt(e.stopHour)
                out.writeInt(e.stopMinute)
                out.writeLong(e.stopEpochMillis)
            }
        }
    }

    private fun loadEntries() {
        if (!AtomicIO.exists(scheduleFileName, configDir)) return
        AtomicIO.readTransacted(scheduleFileName, configDir) { inp ->
            val count = inp.readInt()
            repeat(count) {
                val downloadId = inp.readLong()
                val scheduleType = ScheduleType.valueOf(inp.readUTF())
                val hour = inp.readInt()
                val minute = inp.readInt()
                val dayCount = inp.readInt()
                val daysOfWeek = (0 until dayCount).map { inp.readInt() }.toSet()
                val epochMillis = inp.readLong()
                val hasStopTime = inp.readBoolean()
                val stopHour = inp.readInt()
                val stopMinute = inp.readInt()
                val stopEpochMillis = inp.readLong()
                entries.add(
                    ScheduleEntry(
                        downloadId = downloadId,
                        scheduleType = scheduleType,
                        hour = hour,
                        minute = minute,
                        daysOfWeek = daysOfWeek,
                        epochMillis = epochMillis,
                        hasStopTime = hasStopTime,
                        stopHour = stopHour,
                        stopMinute = stopMinute,
                        stopEpochMillis = stopEpochMillis,
                    )
                )
            }
        }.onFailure { Logger.error("Unable to load schedule entries", it) }
    }
}

// Copyright 2026 XDM Enhanced Contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package xdm.android.torrent

import android.util.Log
import org.libtorrent4j.AlertListener
import org.libtorrent4j.AnnounceEntry
import org.libtorrent4j.Entry
import org.libtorrent4j.Priority
import org.libtorrent4j.SessionManager
import org.libtorrent4j.SessionParams
import org.libtorrent4j.SettingsPack
import org.libtorrent4j.Sha1Hash
import org.libtorrent4j.TcpEndpoint
import org.libtorrent4j.TorrentHandle
import org.libtorrent4j.TorrentInfo as LtTorrentInfo
import org.libtorrent4j.TorrentStatus as LtTorrentStatus
import org.libtorrent4j.Vectors
import org.libtorrent4j.alerts.Alert
import org.libtorrent4j.alerts.AlertType
import org.libtorrent4j.alerts.CacheFlushedAlert
import org.libtorrent4j.alerts.FileErrorAlert
import org.libtorrent4j.alerts.ListenFailedAlert
import org.libtorrent4j.alerts.ListenSucceededAlert
import org.libtorrent4j.alerts.MetadataFailedAlert
import org.libtorrent4j.alerts.MetadataReceivedAlert
import org.libtorrent4j.alerts.SaveResumeDataAlert
import org.libtorrent4j.alerts.SaveResumeDataFailedAlert
import org.libtorrent4j.alerts.SessionStatsAlert
import org.libtorrent4j.alerts.StateChangedAlert
import org.libtorrent4j.alerts.StateUpdateAlert
import org.libtorrent4j.alerts.StorageMovedAlert
import org.libtorrent4j.alerts.StorageMovedFailedAlert
import org.libtorrent4j.alerts.TorrentCheckedAlert
import org.libtorrent4j.alerts.TorrentDeleteFailedAlert
import org.libtorrent4j.alerts.TorrentDeletedAlert
import org.libtorrent4j.alerts.TorrentErrorAlert
import org.libtorrent4j.alerts.TorrentFinishedAlert
import org.libtorrent4j.alerts.TorrentPausedAlert
import org.libtorrent4j.alerts.TorrentRemovedAlert
import org.libtorrent4j.alerts.TorrentResumedAlert
import org.libtorrent4j.swig.add_torrent_params
import org.libtorrent4j.swig.byte_vector
import org.libtorrent4j.swig.error_code
import org.libtorrent4j.swig.libtorrent
import org.libtorrent4j.swig.remove_flags_t
import org.libtorrent4j.swig.resume_data_flags_t
import org.libtorrent4j.swig.session_handle
import org.libtorrent4j.swig.settings_pack
import org.libtorrent4j.swig.torrent_flags_t
import org.libtorrent4j.swig.torrent_handle
import org.libtorrent4j.swig.torrent_info
import xdm.manager.torrent.FilePriority
import xdm.manager.torrent.NativeTorrent
import xdm.manager.torrent.PieceMap
import xdm.manager.torrent.TorrentEngine
import xdm.manager.torrent.TorrentEngineException
import xdm.manager.torrent.TorrentEvent
import xdm.manager.torrent.TorrentEventType
import xdm.manager.torrent.TorrentFile
import xdm.manager.torrent.TorrentFlags
import xdm.manager.torrent.TorrentInfo
import xdm.manager.torrent.TorrentPeer
import xdm.manager.torrent.TorrentState
import xdm.manager.torrent.TorrentStatus
import xdm.manager.torrent.TorrentTracker
import java.io.File
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Pure GPLv3-compatible BitTorrent [TorrentEngine] for Android backed by `org.libtorrent4j` (`libjlibtorrent.so`),
 * bridging XDM's shared [xdm.manager.torrent.TorrentService] without proprietary native binaries.
 */
class Libtorrent4jTorrentEngine(
    private val prepareFolder: (String) -> Boolean = { true },
) : TorrentEngine {

    private val events = LinkedBlockingQueue<TorrentEvent>()
    private val handlesByKey = ConcurrentHashMap<String, TorrentHandle>()
    private val closed = AtomicBoolean(false)

    @Volatile
    private var session: SessionManager? = null

    private val alertListener = object : AlertListener {
        override fun types(): IntArray? = null // receive all enabled alert categories

        override fun alert(alert: Alert<*>?) {
            if (alert == null || closed.get()) return
            try {
                handleAlert(alert)
            } catch (t: Throwable) {
                Log.w(TAG, "Error dispatching libtorrent alert ${alert.type()}", t)
            }
        }
    }

    override fun open(settings: String, state: ByteArray?) {
        closed.set(false)
        val sm = SessionManager()
        sm.addListener(alertListener)
        val sp = parseSettingsPack(settings)
        val params = if (state != null && state.isNotEmpty()) {
            runCatching {
                SessionParams(state).apply { setSettings(sp) }
            }.getOrElse { SessionParams(sp) }
        } else {
            SessionParams(sp)
        }
        sm.start(params)
        session = sm
        Log.i(TAG, "libtorrent4j session started: ${org.libtorrent4j.LibTorrent.version()}")
    }

    override fun applySettings(settings: String) {
        val sm = requireSession()
        val sp = parseSettingsPack(settings)
        sm.applySettings(sp)
    }

    override fun state(): ByteArray? {
        val sm = session ?: return null
        return runCatching { sm.saveState() }.getOrNull()
    }

    override fun listenPort(): Int = session?.swig()?.listen_port()?.coerceAtLeast(0) ?: 0

    private fun prepare(path: String?) {
        if (path != null && !prepareFolder(path)) {
            throw TorrentEngineException(TorrentEngineException.FOLDER_REFUSED, "No write access to $path")
        }
    }

    override fun addTorrent(
        torrent: ByteArray?,
        resume: ByteArray?,
        savePath: String?,
        priorities: ByteArray?,
        flags: Int,
    ): String {
        val sm = requireSession()
        prepare(savePath)
        val dir = savePath?.takeIf { it.isNotBlank() }?.let { File(it).apply { mkdirs() } }
            ?: throw TorrentEngineException(NativeTorrent.E_INVALID, "Save path missing")

        val atp = when {
            resume != null && resume.isNotEmpty() -> {
                val ec = error_code()
                val bv = Vectors.bytes2byte_vector(resume)
                val parsed = libtorrent.read_resume_data_ex(bv, ec)
                if (ec.value() != 0) {
                    if (torrent == null) throw TorrentEngineException(NativeTorrent.E_INVALID, "Invalid resume data: ${ec.message()}")
                    add_torrent_params()
                } else {
                    parsed
                }
            }
            else -> add_torrent_params()
        }

        if (torrent != null && torrent.isNotEmpty()) {
            val ti = LtTorrentInfo(torrent)
            atp.set_ti(ti.swig())
        }
        atp.save_path = dir.absolutePath
        applyAddFlags(atp, flags)

        if (priorities != null && priorities.isNotEmpty()) {
            val pv = byte_vector()
            for (b in priorities) pv.add(b)
            atp.set_file_priorities(pv)
        }

        val handle = addParamsToSession(sm, atp)
        val key = extractKey(handle)
        handlesByKey[key] = handle
        if (priorities != null && priorities.isNotEmpty()) {
            runCatching { applyPriorities(handle, priorities) }
        }
        return key
    }

    override fun addMagnet(uri: String, resume: ByteArray?, savePath: String?, flags: Int): String {
        val sm = requireSession()
        prepare(savePath)
        val dir = savePath?.takeIf { it.isNotBlank() }?.let { File(it).apply { mkdirs() } }
            ?: throw TorrentEngineException(NativeTorrent.E_INVALID, "Save path missing")

        val atp = if (resume != null && resume.isNotEmpty()) {
            val ec = error_code()
            val parsed = libtorrent.read_resume_data_ex(Vectors.bytes2byte_vector(resume), ec)
            if (ec.value() == 0) parsed else parseMagnetParams(uri)
        } else {
            parseMagnetParams(uri)
        }
        atp.save_path = dir.absolutePath
        applyAddFlags(atp, flags)

        val handle = addParamsToSession(sm, atp)
        val key = extractKey(handle).ifEmpty { magnetKey(uri) ?: "" }
        if (key.isEmpty()) throw TorrentEngineException(NativeTorrent.E_INVALID, "Unable to resolve magnet key")
        handlesByKey[key] = handle
        return key
    }

    private fun parseMagnetParams(uri: String): add_torrent_params {
        val ec = error_code()
        val atp = libtorrent.parse_magnet_uri(uri, ec)
        if (ec.value() != 0 || atp == null) {
            throw TorrentEngineException(NativeTorrent.E_INVALID, "Invalid magnet URI: ${ec.message()}")
        }
        return atp
    }

    private fun addParamsToSession(sm: SessionManager, atp: add_torrent_params): TorrentHandle {
        val sh = sm.swig() ?: throw TorrentEngineException(NativeTorrent.E_INVALID, "Session closed")
        val existingKey = runCatching {
            val ih = atp.info_hashes
            val tiPtr = atp.ti_ptr()
            when {
                ih != null && ih.has_v1() -> ih.v1.to_hex().lowercase(Locale.ROOT)
                ih != null && ih.has_v2() -> ih.v2.to_hex().lowercase(Locale.ROOT).take(40)
                tiPtr != null -> extractKey(LtTorrentInfo(tiPtr))
                else -> ""
            }
        }.getOrDefault("")
        if (existingKey.isNotEmpty() && findHandle(existingKey) != null) {
            throw TorrentEngineException(NativeTorrent.E_EXISTS, "already added: $existingKey")
        }
        val ec = error_code()
        val th = sh.add_torrent(atp, ec)
        if (ec.value() != 0 || th == null || !th.is_valid) {
            val msg = ec.message().orEmpty()
            val code = if (msg.contains("duplicate", ignoreCase = true) || msg.contains("already", ignoreCase = true)) {
                NativeTorrent.E_EXISTS
            } else {
                NativeTorrent.E_FAILED
            }
            throw TorrentEngineException(code, msg.ifEmpty { "add_torrent failed" })
        }
        return TorrentHandle(th)
    }

    private fun applyAddFlags(atp: add_torrent_params, flags: Int) {
        var f = atp.flags
        // Always disable libtorrent auto-management unless explicitly requested (XDM owns its queue).
        if (flags and TorrentFlags.AUTO_MANAGED != 0) {
            f = f.or_(org.libtorrent4j.TorrentFlags.AUTO_MANAGED)
        } else {
            f = f.and_(org.libtorrent4j.TorrentFlags.AUTO_MANAGED.inv())
        }
        if (flags and TorrentFlags.PAUSED != 0) {
            f = f.or_(org.libtorrent4j.TorrentFlags.PAUSED)
        } else {
            f = f.and_(org.libtorrent4j.TorrentFlags.PAUSED.inv())
        }
        if (flags and TorrentFlags.SEQUENTIAL != 0) {
            f = f.or_(org.libtorrent4j.TorrentFlags.SEQUENTIAL_DOWNLOAD)
        }
        if (flags and TorrentFlags.UPLOAD_MODE != 0) {
            f = f.or_(org.libtorrent4j.TorrentFlags.UPLOAD_MODE)
        }
        if (flags and TorrentFlags.DISABLE_PEX != 0) {
            f = f.or_(org.libtorrent4j.TorrentFlags.DISABLE_PEX)
        }
        atp.flags = f
    }

    override fun pause(key: String) {
        requireHandle(key).pause()
    }

    override fun resume(key: String) {
        requireHandle(key).resume()
    }

    override fun remove(key: String, deleteFiles: Boolean) {
        val sm = requireSession()
        val handle = requireHandle(key)
        handlesByKey.remove(key)
        if (deleteFiles) {
            sm.remove(handle, session_handle.delete_files)
        } else {
            sm.remove(handle, remove_flags_t())
        }
    }

    override fun recheck(key: String) {
        requireHandle(key).forceRecheck()
    }

    override fun reannounce(key: String) {
        requireHandle(key).forceReannounce()
    }

    override fun setFilePriorities(key: String, priorities: ByteArray) {
        applyPriorities(requireHandle(key), priorities)
    }

    private fun applyPriorities(handle: TorrentHandle, priorities: ByteArray) {
        val ti = handle.torrentFile() ?: return
        val count = ti.files().numFiles()
        if (count <= 0) return
        val arr = Array(count) { i ->
            val p = if (priorities.isEmpty()) FilePriority.NORMAL else priorities.getOrElse(i) { FilePriority.NORMAL }
            toLtPriority(p)
        }
        handle.prioritizeFiles(arr)
    }

    override fun setFlags(key: String, set: Int, clear: Int) {
        val handle = requireHandle(key)
        fun toLtFlags(mask: Int): torrent_flags_t {
            var f = torrent_flags_t()
            if (mask and TorrentFlags.PAUSED != 0) f = f.or_(org.libtorrent4j.TorrentFlags.PAUSED)
            if (mask and TorrentFlags.SEQUENTIAL != 0) f = f.or_(org.libtorrent4j.TorrentFlags.SEQUENTIAL_DOWNLOAD)
            if (mask and TorrentFlags.UPLOAD_MODE != 0) f = f.or_(org.libtorrent4j.TorrentFlags.UPLOAD_MODE)
            if (mask and TorrentFlags.AUTO_MANAGED != 0) f = f.or_(org.libtorrent4j.TorrentFlags.AUTO_MANAGED)
            if (mask and TorrentFlags.DISABLE_PEX != 0) f = f.or_(org.libtorrent4j.TorrentFlags.DISABLE_PEX)
            return f
        }
        if (set != 0) handle.setFlags(toLtFlags(set))
        if (clear != 0) handle.unsetFlags(toLtFlags(clear))
    }

    override fun setLimits(key: String, downloadBps: Int, uploadBps: Int, maxConnections: Int) {
        val handle = requireHandle(key)
        handle.downloadLimit = downloadBps.coerceAtLeast(0)
        handle.uploadLimit = uploadBps.coerceAtLeast(0)
        if (maxConnections > 0) handle.swig().set_max_connections(maxConnections)
    }

    override fun moveStorage(key: String, path: String) {
        prepare(path)
        requireHandle(key).moveStorage(path)
    }

    override fun addTracker(key: String, url: String, tier: Int) {
        val handle = requireHandle(key)
        val entry = AnnounceEntry(url)
        entry.tier(tier.toShort())
        handle.addTracker(entry)
    }

    override fun requestResume(key: String, flags: Int) {
        val handle = requireHandle(key)
        var rf = TorrentHandle.SAVE_INFO_DICT
        if (flags and TorrentFlags.RESUME_IF_MODIFIED != 0) {
            rf = rf.or_(TorrentHandle.ONLY_IF_MODIFIED)
        }
        handle.saveResumeData(rf)
    }

    override fun flush(key: String) {
        requireHandle(key).flushCache()
    }

    override fun requestResumeAll(flags: Int): Int {
        var count = 0
        for ((_, handle) in handlesByKey) {
            if (!handle.isValid) continue
            runCatching {
                var rf = TorrentHandle.SAVE_INFO_DICT
                if (flags and TorrentFlags.RESUME_IF_MODIFIED != 0) {
                    rf = rf.or_(TorrentHandle.ONLY_IF_MODIFIED)
                }
                handle.saveResumeData(rf)
                count++
            }
        }
        return count
    }

    override fun addPeer(key: String, ip: String, port: Int) {
        requireHandle(key).swig().connect_peer(TcpEndpoint(ip, port).swig())
    }

    override fun postUpdates() {
        session?.postTorrentUpdates()
    }

    override fun postSessionStats() {
        session?.postDhtStats()
        session?.postSessionStats()
    }

    override fun poll(timeoutMs: Int): List<TorrentEvent> {
        val first = events.poll(timeoutMs.toLong(), TimeUnit.MILLISECONDS) ?: return emptyList()
        val out = ArrayList<TorrentEvent>(16)
        out.add(first)
        events.drainTo(out, 256)
        return out
    }

    override fun info(key: String): TorrentInfo? {
        val handle = findHandle(key) ?: return null
        val ti = handle.torrentFile() ?: return null
        val progresses = runCatching { handle.fileProgress() }.getOrNull()
        val priorities = runCatching { handle.filePriorities() }.getOrNull()
        return toTorrentInfo(ti, progresses, priorities)
    }

    override fun metadata(key: String): ByteArray? {
        val handle = findHandle(key) ?: return null
        if (handle.torrentFile() == null) return null
        return runCatching {
            val atp = handle.swig().get_resume_data(torrent_handle.save_info_dict)
            val buf = libtorrent.write_torrent_file_buf_ex(atp)
            Vectors.byte_vector2bytes(buf)
        }.getOrNull()
    }

    override fun pieces(key: String): PieceMap? {
        val handle = findHandle(key) ?: return null
        val ti = handle.torrentFile() ?: return null
        val n = ti.numPieces()
        if (n <= 0) return null
        val st = handle.status(TorrentHandle.QUERY_PIECES)
        val pieces = st.pieces() ?: return null
        val bits = ByteArray((n + 7) / 8)
        for (i in 0 until n) {
            if (pieces.getBit(i)) {
                bits[i ushr 3] = (bits[i ushr 3].toInt() or (1 shl (7 - (i and 7)))).toByte()
            }
        }
        return PieceMap(n, bits)
    }

    override fun peers(key: String): List<TorrentPeer> {
        val handle = findHandle(key) ?: return emptyList()
        return runCatching {
            handle.peerInfo().map { p ->
                val ipFull = p.ip().orEmpty()
                val ip = ipFull.substringBeforeLast(':')
                val port = ipFull.substringAfterLast(':', "0").toIntOrNull() ?: 0
                val ltFlags = p.flags()
                var f = 0
                if (ltFlags and 0x400 != 0) f = f or TorrentPeer.SEED
                if (ltFlags and 0x20 != 0) f = f or TorrentPeer.INCOMING
                if (ltFlags and 0x80 != 0 || ltFlags and 0x100 != 0) f = f or TorrentPeer.ENCRYPTED
                if (ltFlags and 0x40000 != 0) f = f or TorrentPeer.UTP
                if (ltFlags and 0x01 != 0) f = f or TorrentPeer.INTERESTED
                if (ltFlags and 0x02 != 0) f = f or TorrentPeer.CHOKED
                if (ltFlags and 0x04 != 0) f = f or TorrentPeer.REMOTE_INTERESTED
                if (ltFlags and 0x08 != 0) f = f or TorrentPeer.REMOTE_CHOKED
                if (ltFlags and 0x800 != 0) f = f or TorrentPeer.SNUBBED

                val ltSrc = p.source().toInt()
                var s = 0
                if (ltSrc and 0x01 != 0) s = s or TorrentPeer.SRC_TRACKER
                if (ltSrc and 0x02 != 0) s = s or TorrentPeer.SRC_DHT
                if (ltSrc and 0x04 != 0) s = s or TorrentPeer.SRC_PEX
                if (ltSrc and 0x08 != 0) s = s or TorrentPeer.SRC_LSD
                if (ltSrc and 0x10 != 0) s = s or TorrentPeer.SRC_RESUME
                if (ltSrc and 0x20 != 0) s = s or TorrentPeer.SRC_INCOMING

                TorrentPeer(
                    ip = ip,
                    port = port,
                    client = p.client().orEmpty(),
                    flags = f,
                    sources = s,
                    downloadRate = p.downSpeed(),
                    uploadRate = p.upSpeed(),
                    totalDownload = p.totalDownload(),
                    totalUpload = p.totalUpload(),
                    progressPpm = p.progressPpm(),
                )
            }
        }.getOrDefault(emptyList())
    }

    override fun trackers(key: String): List<TorrentTracker> {
        val handle = findHandle(key) ?: return emptyList()
        return runCatching {
            val nowSec = System.currentTimeMillis() / 1000L
            handle.trackers().map { tr ->
                val ep = tr.endpoints().firstOrNull()
                val ih = (ep?.infohashV1() ?: ep?.infohashV2())?.swig()
                val fails = ih?.fails?.toInt() ?: 0
                val updating = ih?.updating == true
                val message = ih?.message.orEmpty()
                val status = when {
                    updating -> TorrentTracker.UPDATING
                    fails > 0 || message.isNotEmpty() -> TorrentTracker.ERROR
                    ep != null -> TorrentTracker.WORKING
                    else -> TorrentTracker.NOT_CONTACTED
                }
                val nextAnnounce = ih?.get_next_announce()?.let { if (it > 0) nowSec + it else 0L } ?: 0L
                TorrentTracker(
                    url = tr.url().orEmpty(),
                    tier = tr.tier().toInt(),
                    source = tr.source().toInt(),
                    status = status,
                    seeds = ih?.scrape_complete ?: -1,
                    peers = ih?.scrape_incomplete ?: -1,
                    downloaded = ih?.scrape_downloaded ?: -1,
                    fails = fails,
                    nextAnnounce = nextAnnounce,
                    message = message,
                )
            }
        }.getOrDefault(emptyList())
    }

    override fun close() {
        if (!closed.compareAndSet(false, true)) return
        val sm = session
        session = null
        handlesByKey.clear()
        if (sm != null) {
            runCatching { sm.removeListener(alertListener) }
            runCatching { sm.stop() }
        }
    }

    override fun parseTorrent(torrent: ByteArray): TorrentInfo? {
        if (torrent.isEmpty() || torrent.size > MAX_TORRENT_BYTES) return null
        return runCatching {
            val ec = error_code()
            val atp = add_torrent_params.load_torrent_buffer(Vectors.bytes2byte_vector(torrent), ec)
            val ti = if (ec.value() == 0 && atp?.ti_ptr() != null) LtTorrentInfo(atp.ti_ptr()) else LtTorrentInfo(torrent)
            val comment = if (ec.value() == 0) atp?.comment.orEmpty() else ""
            val creator = if (ec.value() == 0) atp?.created_by.orEmpty() else ""
            val created = if (ec.value() == 0) atp?.creation_date ?: 0L else 0L
            toTorrentInfo(ti, null, null, comment, creator, created)
        }.getOrNull()
    }

    override fun magnetKey(uri: String): String? = parseMagnetKey(uri)

    // ---- Alert mapping ----------------------------------------------------------------------------

    private fun handleAlert(alert: Alert<*>) {
        when (alert) {
            is MetadataReceivedAlert -> {
                val key = resolveAlertKey(alert.handle())
                if (key.isNotEmpty()) {
                    handlesByKey[key] = alert.handle()
                    events.offer(TorrentEvent(TorrentEventType.METADATA, key))
                }
            }
            is MetadataFailedAlert -> {
                val key = resolveAlertKey(alert.handle())
                if (key.isNotEmpty()) {
                    events.offer(TorrentEvent(TorrentEventType.METADATA_FAILED, key, alert.error.value, alert.error.message.orEmpty()))
                }
            }
            is StateChangedAlert -> {
                val key = resolveAlertKey(alert.handle())
                if (key.isNotEmpty()) {
                    events.offer(TorrentEvent(TorrentEventType.STATE, key, state = mapState(alert.state)))
                }
            }
            is TorrentFinishedAlert -> {
                val key = resolveAlertKey(alert.handle())
                if (key.isNotEmpty()) events.offer(TorrentEvent(TorrentEventType.FINISHED, key))
            }
            is TorrentPausedAlert -> {
                val key = resolveAlertKey(alert.handle())
                if (key.isNotEmpty()) events.offer(TorrentEvent(TorrentEventType.PAUSED, key))
            }
            is TorrentResumedAlert -> {
                val key = resolveAlertKey(alert.handle())
                if (key.isNotEmpty()) events.offer(TorrentEvent(TorrentEventType.RESUMED, key))
            }
            is TorrentErrorAlert -> {
                val key = resolveAlertKey(alert.handle())
                if (key.isNotEmpty()) {
                    events.offer(TorrentEvent(TorrentEventType.ERROR, key, alert.error().value, alert.error().message.orEmpty()))
                }
            }
            is FileErrorAlert -> {
                val key = resolveAlertKey(alert.handle())
                if (key.isNotEmpty()) {
                    events.offer(TorrentEvent(TorrentEventType.ERROR, key, alert.error().value, alert.error().message.orEmpty()))
                }
            }
            is SaveResumeDataAlert -> {
                val key = resolveAlertKey(alert.handle())
                if (key.isNotEmpty()) {
                    val data = runCatching {
                        val buf = libtorrent.write_resume_data_buf_ex(alert.params().swig())
                        Vectors.byte_vector2bytes(buf)
                    }.getOrNull()
                    if (data != null) {
                        events.offer(TorrentEvent(TorrentEventType.RESUME_DATA, key, data = data))
                    } else {
                        events.offer(TorrentEvent(TorrentEventType.RESUME_FAILED, key, message = "Failed to encode resume data"))
                    }
                }
            }
            is SaveResumeDataFailedAlert -> {
                val key = resolveAlertKey(alert.handle())
                if (key.isNotEmpty()) {
                    val msg = alert.error().message.orEmpty()
                    val type = if (msg.contains("not modified", ignoreCase = true)) {
                        TorrentEventType.RESUME_SKIPPED
                    } else {
                        TorrentEventType.RESUME_FAILED
                    }
                    events.offer(TorrentEvent(type, key, alert.error().value, msg))
                }
            }
            is StorageMovedAlert -> {
                val key = resolveAlertKey(alert.handle())
                if (key.isNotEmpty()) events.offer(TorrentEvent(TorrentEventType.MOVED, key, path = alert.storagePath()))
            }
            is StorageMovedFailedAlert -> {
                val key = resolveAlertKey(alert.handle())
                if (key.isNotEmpty()) {
                    events.offer(TorrentEvent(TorrentEventType.MOVE_FAILED, key, alert.error().value, alert.error().message.orEmpty()))
                }
            }
            is TorrentRemovedAlert -> {
                val key = extractKey(alert.infoHashes)
                if (key.isNotEmpty()) {
                    handlesByKey.remove(key)
                    events.offer(TorrentEvent(TorrentEventType.REMOVED, key))
                }
            }
            is TorrentDeletedAlert -> {
                val key = extractKey(alert.infoHashes)
                if (key.isNotEmpty()) {
                    handlesByKey.remove(key)
                    events.offer(TorrentEvent(TorrentEventType.DELETED, key))
                }
            }
            is TorrentDeleteFailedAlert -> {
                val key = extractKey(alert.infoHashes)
                if (key.isNotEmpty()) {
                    events.offer(TorrentEvent(TorrentEventType.DELETE_FAILED, key, alert.error.value, alert.error.message.orEmpty()))
                }
            }
            is TorrentCheckedAlert -> {
                val key = resolveAlertKey(alert.handle())
                if (key.isNotEmpty()) events.offer(TorrentEvent(TorrentEventType.CHECKED, key))
            }
            is CacheFlushedAlert -> {
                val key = resolveAlertKey(alert.handle())
                if (key.isNotEmpty()) events.offer(TorrentEvent(TorrentEventType.FLUSHED, key))
            }
            is ListenSucceededAlert -> {
                events.offer(TorrentEvent(TorrentEventType.LISTEN_OK, "", port = alert.port()))
            }
            is ListenFailedAlert -> {
                events.offer(TorrentEvent(TorrentEventType.LISTEN_FAILED, "", alert.error().value, alert.message().orEmpty()))
            }
            is StateUpdateAlert -> {
                for (st in alert.status()) {
                    val mapped = mapStatus(st)
                    if (mapped.key.isNotEmpty()) {
                        events.offer(TorrentEvent(TorrentEventType.STATUS, mapped.key, status = mapped))
                    }
                }
            }
            is SessionStatsAlert -> {
                val nodes = runCatching { session?.dhtNodes() ?: 0L }.getOrDefault(0L)
                events.offer(TorrentEvent(TorrentEventType.SESSION_STATS, "", dhtNodes = nodes))
            }
        }
    }

    // ---- Helpers ----------------------------------------------------------------------------------

    private fun requireSession(): SessionManager =
        session ?: throw TorrentEngineException(NativeTorrent.E_INVALID, "Session closed")

    private fun findHandle(key: String): TorrentHandle? {
        handlesByKey[key]?.takeIf { it.isValid }?.let { return it }
        val sm = session ?: return null
        val sha = runCatching { Sha1Hash.parseHex(key.take(40)) }.getOrNull() ?: return null
        val found = runCatching { sm.find(sha) }.getOrNull()?.takeIf { it.isValid } ?: return null
        handlesByKey[key] = found
        return found
    }

    private fun requireHandle(key: String): TorrentHandle =
        findHandle(key) ?: throw TorrentEngineException(NativeTorrent.E_NOT_FOUND, "Torrent not found: $key")

    private fun resolveAlertKey(handle: TorrentHandle?): String {
        if (handle == null) return ""
        val key = extractKey(handle)
        if (key.isNotEmpty()) return key
        return handlesByKey.entries.firstOrNull { it.value == handle }?.key.orEmpty()
    }

    private fun extractKey(handle: TorrentHandle): String = runCatching {
        val ih = handle.swig().info_hashes()
        when {
            ih != null && ih.has_v1() -> ih.v1.to_hex().lowercase(Locale.ROOT)
            ih != null && ih.has_v2() -> ih.v2.to_hex().lowercase(Locale.ROOT).take(40)
            else -> handle.infoHash()?.toHex()?.lowercase(Locale.ROOT).orEmpty()
        }
    }.getOrDefault("")

    private fun extractKey(ih: org.libtorrent4j.InfoHash?): String {
        if (ih == null) return ""
        return runCatching {
            val best = ih.best?.toHex()?.lowercase(Locale.ROOT)
            if (!best.isNullOrBlank()) best.take(40) else ""
        }.getOrDefault("")
    }

    private fun extractKey(ti: LtTorrentInfo): String = runCatching {
        val ih = ti.swig().info_hashes()
        when {
            ih != null && ih.has_v1() -> ih.v1.to_hex().lowercase(Locale.ROOT)
            ih != null && ih.has_v2() -> ih.v2.to_hex().lowercase(Locale.ROOT).take(40)
            else -> ti.infoHash()?.toHex()?.lowercase(Locale.ROOT).orEmpty()
        }
    }.getOrDefault("")

    private fun toTorrentInfo(
        ti: LtTorrentInfo,
        progresses: LongArray?,
        priorities: Array<Priority>?,
        comment: String = "",
        creator: String = "",
        creationDate: Long = 0L,
    ): TorrentInfo {
        val ih = runCatching { ti.swig().info_hashes() }.getOrNull()
        val v1 = if (ih != null && ih.has_v1()) ih.v1.to_hex().lowercase(Locale.ROOT) else ""
        val v2 = if (ih != null && ih.has_v2()) ih.v2.to_hex().lowercase(Locale.ROOT) else ""
        val fs = ti.files()
        val n = fs.numFiles()
        val files = ArrayList<TorrentFile>(n)
        for (i in 0 until n) {
            val size = fs.fileSize(i)
            val done = progresses?.getOrNull(i) ?: 0L
            val prio = priorities?.getOrNull(i)?.let(::fromLtPriority) ?: FilePriority.NORMAL
            var attr = 0
            if (fs.padFileAt(i)) attr = attr or TorrentFile.ATTR_PAD
            val path = fs.filePath(i).replace('\\', '/')
            files.add(TorrentFile(size = size, done = done, priority = prio, attributes = attr, path = path))
        }
        return TorrentInfo(
            v1 = v1.ifEmpty { if (v2.isEmpty()) ti.infoHash()?.toHex()?.lowercase(Locale.ROOT).orEmpty() else "" },
            v2 = v2,
            name = ti.name().orEmpty(),
            totalSize = ti.totalSize(),
            pieceLength = ti.pieceLength(),
            numPieces = ti.numPieces(),
            flags = if (ti.isPrivate) 0x1 else 0,
            comment = comment,
            creator = creator,
            creationDate = creationDate,
            files = files,
        )
    }

    private fun mapStatus(st: LtTorrentStatus): TorrentStatus {
        val key = runCatching {
            val ih = st.swig().info_hashes
            when {
                ih != null && ih.has_v1() -> ih.v1.to_hex().lowercase(Locale.ROOT)
                ih != null && ih.has_v2() -> ih.v2.to_hex().lowercase(Locale.ROOT).take(40)
                else -> st.infoHashes?.best?.toHex()?.lowercase(Locale.ROOT)?.take(40).orEmpty()
            }
        }.getOrDefault("")
        val ltFlags = st.flags()
        var flags = 0
        if (ltFlags.and_(org.libtorrent4j.TorrentFlags.PAUSED).non_zero()) flags = flags or TorrentStatus.SF_PAUSED
        if (ltFlags.and_(org.libtorrent4j.TorrentFlags.AUTO_MANAGED).non_zero()) flags = flags or TorrentStatus.SF_AUTO_MANAGED
        if (ltFlags.and_(org.libtorrent4j.TorrentFlags.SEQUENTIAL_DOWNLOAD).non_zero()) flags = flags or TorrentStatus.SF_SEQUENTIAL
        if (ltFlags.and_(org.libtorrent4j.TorrentFlags.UPLOAD_MODE).non_zero()) flags = flags or TorrentStatus.SF_UPLOAD_MODE
        if (st.hasMetadata()) flags = flags or TorrentStatus.SF_HAS_METADATA
        if (st.isFinished) flags = flags or TorrentStatus.SF_FINISHED
        if (st.isSeeding) flags = flags or TorrentStatus.SF_SEEDING
        val errMsg = runCatching { st.errorCode()?.message.orEmpty() }.getOrDefault("")
        if (errMsg.isNotEmpty()) flags = flags or TorrentStatus.SF_ERRORED
        if (st.isMovingStorage) flags = flags or TorrentStatus.SF_MOVING
        if (st.needSaveResumeData().non_zero()) flags = flags or TorrentStatus.SF_NEED_SAVE

        val numPieces = runCatching { findHandle(key)?.torrentFile()?.numPieces() ?: 0 }.getOrDefault(0)
        val avail = st.distributedCopies().let { if (it < 0f) -1 else (it * 1000f).toInt() }
        return TorrentStatus(
            key = key,
            state = mapState(st.state()),
            flags = flags,
            totalWanted = st.totalWanted(),
            totalWantedDone = st.totalWantedDone(),
            totalDone = st.totalDone(),
            allTimeDownload = st.allTimeDownload(),
            allTimeUpload = st.allTimeUpload(),
            downloadRate = st.downloadPayloadRate(),
            uploadRate = st.uploadPayloadRate(),
            peers = st.numPeers(),
            seeds = st.numSeeds(),
            complete = st.numComplete(),
            incomplete = st.numIncomplete(),
            connections = st.numConnections(),
            progressPpm = st.progressPpm(),
            addedTime = st.addedTime(),
            completedTime = st.completedTime(),
            activeSeconds = st.activeDuration(),
            seedingSeconds = st.seedingDuration(),
            availabilityMilli = avail,
            numPieces = numPieces,
            piecesDone = st.numPieces(),
            name = st.name().orEmpty(),
            savePath = st.swig().save_path.orEmpty(),
            error = errMsg,
        )
    }

    private fun mapState(s: LtTorrentStatus.State): Int = when (s) {
        LtTorrentStatus.State.CHECKING_FILES -> TorrentState.CHECKING_FILES
        LtTorrentStatus.State.DOWNLOADING_METADATA -> TorrentState.DOWNLOADING_METADATA
        LtTorrentStatus.State.DOWNLOADING -> TorrentState.DOWNLOADING
        LtTorrentStatus.State.FINISHED -> TorrentState.FINISHED
        LtTorrentStatus.State.SEEDING -> TorrentState.SEEDING
        LtTorrentStatus.State.CHECKING_RESUME_DATA -> TorrentState.CHECKING_RESUME_DATA
        else -> TorrentState.DOWNLOADING
    }

    private fun toLtPriority(p: Byte): Priority = when (p) {
        FilePriority.SKIP -> Priority.IGNORE
        FilePriority.LOW -> Priority.LOW
        FilePriority.HIGH -> Priority.TOP_PRIORITY
        else -> Priority.DEFAULT
    }

    private fun fromLtPriority(p: Priority): Byte = when (p) {
        Priority.IGNORE -> FilePriority.SKIP
        Priority.LOW, Priority.TWO, Priority.THREE -> FilePriority.LOW
        Priority.SIX, Priority.TOP_PRIORITY -> FilePriority.HIGH
        else -> FilePriority.NORMAL
    }

    private fun parseSettingsPack(lines: String): SettingsPack {
        val sp = SettingsPack()
        val map = LinkedHashMap<String, String>()
        for (raw in lines.lineSequence()) {
            val line = raw.trim()
            if (line.isEmpty() || line.startsWith('#')) continue
            val eq = line.indexOf('=')
            if (eq <= 0) continue
            map[line.substring(0, eq).trim()] = line.substring(eq + 1).trim()
        }
        // Enable the alert categories TorrentService listens to.
        val alertMask = org.libtorrent4j.alerts.Alert.ALL_CATEGORIES
            .and_(org.libtorrent4j.alerts.Alert.PEER_LOG_NOTIFICATION.inv())
            .and_(org.libtorrent4j.alerts.Alert.SESSION_LOG_NOTIFICATION.inv())
            .and_(org.libtorrent4j.alerts.Alert.TORRENT_LOG_NOTIFICATION.inv())
        sp.setInteger(settings_pack.int_types.alert_mask.swigValue(), alertMask.to_int())

        map["download_rate_limit"]?.toIntOrNull()?.let { sp.downloadRateLimit(it) }
        map["upload_rate_limit"]?.toIntOrNull()?.let { sp.uploadRateLimit(it) }
        map["connections_limit"]?.toIntOrNull()?.let { sp.connectionsLimit(it) }
        map["active_downloads"]?.toIntOrNull()?.let { sp.activeDownloads(it) }
        map["active_seeds"]?.toIntOrNull()?.let { sp.activeSeeds(it) }
        map["active_limit"]?.toIntOrNull()?.let { sp.activeLimit(it) }
        map["active_checking"]?.toIntOrNull()?.let {
            sp.setInteger(settings_pack.int_types.active_checking.swigValue(), it)
        }
        map["listen_interfaces"]?.takeIf { it.isNotEmpty() }?.let { sp.listenInterfaces(it) }
        map["dht_bootstrap_nodes"]?.takeIf { it.isNotEmpty() }?.let {
            sp.setString(settings_pack.string_types.dht_bootstrap_nodes.swigValue(), it)
        }
        map["user_agent"]?.takeIf { it.isNotEmpty() }?.let {
            sp.setString(settings_pack.string_types.user_agent.swigValue(), it)
        }
        map["peer_fingerprint"]?.takeIf { it.isNotEmpty() }?.let {
            sp.setString(settings_pack.string_types.peer_fingerprint.swigValue(), it)
        }
        map["enable_dht"]?.toBooleanStrictOrNull()?.let { sp.setEnableDht(it) }
        map["enable_lsd"]?.toBooleanStrictOrNull()?.let { sp.setEnableLsd(it) }
        map["enable_upnp"]?.toBooleanStrictOrNull()?.let {
            sp.setBoolean(settings_pack.bool_types.enable_upnp.swigValue(), it)
        }
        map["enable_natpmp"]?.toBooleanStrictOrNull()?.let {
            sp.setBoolean(settings_pack.bool_types.enable_natpmp.swigValue(), it)
        }
        map["rate_limit_ip_overhead"]?.toBooleanStrictOrNull()?.let {
            sp.setBoolean(settings_pack.bool_types.rate_limit_ip_overhead.swigValue(), it)
        }
        map["validate_https_trackers"]?.toBooleanStrictOrNull()?.let {
            sp.setBoolean(settings_pack.bool_types.validate_https_trackers.swigValue(), it)
        }
        map["ssrf_mitigation"]?.toBooleanStrictOrNull()?.let {
            sp.setBoolean(settings_pack.bool_types.ssrf_mitigation.swigValue(), it)
        }
        map["in_enc_policy"]?.toIntOrNull()?.let {
            sp.setInteger(settings_pack.int_types.in_enc_policy.swigValue(), it)
        }
        map["out_enc_policy"]?.toIntOrNull()?.let {
            sp.setInteger(settings_pack.int_types.out_enc_policy.swigValue(), it)
        }
        map["proxy_type"]?.toIntOrNull()?.let {
            sp.setInteger(settings_pack.int_types.proxy_type.swigValue(), it)
        }
        map["proxy_hostname"]?.let {
            sp.setString(settings_pack.string_types.proxy_hostname.swigValue(), it)
        }
        map["proxy_port"]?.toIntOrNull()?.let {
            sp.setInteger(settings_pack.int_types.proxy_port.swigValue(), it)
        }
        map["proxy_username"]?.let {
            sp.setString(settings_pack.string_types.proxy_username.swigValue(), it)
        }
        map["proxy_password"]?.let {
            sp.setString(settings_pack.string_types.proxy_password.swigValue(), it)
        }
        map["proxy_hostnames"]?.toBooleanStrictOrNull()?.let {
            sp.setBoolean(settings_pack.bool_types.proxy_hostnames.swigValue(), it)
        }
        map["proxy_tracker_connections"]?.toBooleanStrictOrNull()?.let {
            sp.setBoolean(settings_pack.bool_types.proxy_tracker_connections.swigValue(), it)
        }
        map["proxy_peer_connections"]?.toBooleanStrictOrNull()?.let {
            sp.setBoolean(settings_pack.bool_types.proxy_peer_connections.swigValue(), it)
        }
        return sp
    }

    companion object {
        private const val TAG = "XdmLibtorrent4j"
        private const val MAX_TORRENT_BYTES = 50 * 1024 * 1024

        private val BTIH_HEX = Regex("""[?&]xt=urn:btih:([0-9a-fA-F]{40})(?:&|$)""", RegexOption.IGNORE_CASE)
        private val BTIH_B32 = Regex("""[?&]xt=urn:btih:([A-Za-z2-7]{32})(?:&|$)""", RegexOption.IGNORE_CASE)
        private val BTMH_HEX = Regex("""[?&]xt=urn:btmh:1220([0-9a-fA-F]{64})(?:&|$)""", RegexOption.IGNORE_CASE)

        /** Verifies that `libtorrent4j`'s native library is packaged and loadable on this ABI. */
        fun isAvailable(): Boolean = runCatching {
            org.libtorrent4j.LibTorrent.version().isNotBlank()
        }.onFailure {
            Log.w(TAG, "libtorrent4j native library unavailable: ${it.message}")
        }.getOrDefault(false)

        /** Pure-Kotlin magnet info-hash extractor (supports v1 hex, v1 base32, and v2 btmh). */
        fun parseMagnetKey(uri: String): String? {
            val trimmed = uri.trim()
            if (!trimmed.startsWith("magnet:?", ignoreCase = true)) return null
            BTIH_HEX.find(trimmed)?.groupValues?.get(1)?.let { return it.lowercase(Locale.ROOT) }
            BTIH_B32.find(trimmed)?.groupValues?.get(1)?.let { b32 ->
                decodeBase32ToHex(b32)?.let { return it }
            }
            BTMH_HEX.find(trimmed)?.groupValues?.get(1)?.let { return it.lowercase(Locale.ROOT).take(40) }
            return null
        }

        internal fun decodeBase32ToHex(input: String): String? {
            val upper = input.uppercase(Locale.ROOT)
            val out = ByteArray((upper.length * 5) / 8)
            var buffer = 0
            var bitsLeft = 0
            var index = 0
            for (ch in upper) {
                val v = when (ch) {
                    in 'A'..'Z' -> ch - 'A'
                    in '2'..'7' -> ch - '2' + 26
                    else -> return null
                }
                buffer = (buffer shl 5) or v
                bitsLeft += 5
                if (bitsLeft >= 8) {
                    bitsLeft -= 8
                    if (index < out.size) out[index++] = ((buffer shr bitsLeft) and 0xFF).toByte()
                }
            }
            if (index != 20) return null
            return out.joinToString("") { "%02x".format(it) }
        }
    }
}

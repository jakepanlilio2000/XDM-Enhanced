package xdm.core

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import xdm.core.downloaders.HttpDownloadTaskInfo
import xdm.core.downloaders.web.http.HttpDownloaderTask
import xdm.core.network.http.impl.HttpClientImpl
import xdm.core.util.httpDateMillis
import java.io.File
import java.nio.file.Files
import java.util.concurrent.TimeUnit
import kotlin.random.Random

class TestServerTime {
    private lateinit var root: File
    private lateinit var configDir: File
    private lateinit var outDir: File
    private lateinit var server: MockHttpServer

    private val serverDate = "Wed, 15 Jan 2025 12:34:56 GMT"
    private val expectedMillis = 1736944496000L

    @BeforeEach
    fun setup() {
        root = Files.createTempDirectory("xdm-server-time").toFile()
        configDir = File(root, "config").apply { mkdirs() }
        outDir = File(root, "out").apply { mkdirs() }
        server = MockHttpServer()
        FastRetries.install()
    }

    @AfterEach
    fun tearDown() {
        FastRetries.reset()
        server.stop()
        root.deleteRecursively()
    }

    @Test
    fun httpDateMillisParsesStrictly() {
        assertEquals(expectedMillis, httpDateMillis(serverDate))
        assertNull(httpDateMillis(null))
        assertNull(httpDateMillis(""))
        assertNull(httpDateMillis("not a date"))
        assertNull(httpDateMillis("Thu, 01 Jan 1970 00:00:00 GMT"))
        assertNull(httpDateMillis("Wed, 15 Jan 2025 12:34:56 GMT trailing"))
        assertNull(httpDateMillis("Sun, 30 Feb 2025 12:00:00 GMT"))
    }

    @Test
    fun appliesServerLastModifiedWhenEnabled() {
        val payload = Random(1).nextBytes(4096)
        server.register("/dated.bin", Endpoint(payload, lastModified = serverDate))
        val host = TestDownloadHost(configDir.absolutePath, outDir.absolutePath, outDir.absolutePath)
        val task = HttpDownloadTaskInfo(
            id = 101L,
            url = server.url("/dated.bin"),
            fileName = "dated.bin",
            respectFileName = true,
            cookie = null,
            headers = null,
            origin = null,
            categoryId = null,
            targetFolder = outDir.absolutePath,
            maxPiece = 2,
            authInfo = null,
            knownFileSize = null,
        )
        HttpDownloaderTask(
            task, host, HttpClientImpl(2), configDir.absolutePath,
            TestConfig(maxSegments = 2, maxRetries = 1, getServerTime = true)
        ).start()
        assertTrue(host.latch.await(30, TimeUnit.SECONDS), "download did not finish")
        val finalFile = File(host.success!!.finalOutputFolder, host.success!!.finalFileName)
        assertEquals(expectedMillis, finalFile.lastModified())
    }
}

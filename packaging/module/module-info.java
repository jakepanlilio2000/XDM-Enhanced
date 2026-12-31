/*
 * The bundles' app module: the whole fat jar (XDM, Kotlin, kotlinx-serialization, OkHttp, okio, FlatLaf)
 * as one module, linked into the runtime image by jlink (packaging/ModularJar.java builds the jar).
 *
 * Why a module at all: the JVM checks a classpath jar against the AppCDS archive by size and exact
 * mtime, and an MSI install moves the mtime by the time-zone difference between the build machine and
 * the installing one (cabinets store local time). Classes in the runtime image are checked by size only
 * (APPCDS.md).
 *
 * open: reflection and resource lookups into every package work as they do on the classpath.
 * requires: what jdeps reports (java.desktop, java.logging) plus jdk.unsupported (sun.misc.Unsafe,
 * reached reflectively by the Kotlin/okio stack). jdk.crypto.ec is only linked into the image.
 * uses: every ServiceLoader.load in the jar; a named module must declare it or the call throws.
 * exports xdm.app: makes the module a default root, so a class-path launch still finds AppMain in the
 * image. That is what a per-user launcher .cfg from before the module says (JitOverride's Full JIT copy:
 * app.classpath=$APPDIR/xdm-app.jar, a jar no longer installed); XDM then starts and sync() rewrites it.
 * exports xdm.plugin.api.*: exposes the public plugin SPI packages to external plugins.
 */
open module xdm.app {
    requires java.desktop;
    requires java.logging;
    requires jdk.unsupported;

    exports xdm.app;
    exports xdm.plugin.api;
    exports xdm.plugin.api.commands;
    exports xdm.plugin.api.download;
    exports xdm.plugin.api.enrichment;
    exports xdm.plugin.api.events;
    exports xdm.plugin.api.format;
    exports xdm.plugin.api.media;
    exports xdm.plugin.api.models;
    exports xdm.plugin.api.network;
    exports xdm.plugin.api.processors;
    exports xdm.plugin.api.ui;
    exports xdm.plugin.api.url;

    uses com.formdev.flatlaf.FlatDefaultsAddon;
    uses javax.accessibility.AccessibilityProvider;
}

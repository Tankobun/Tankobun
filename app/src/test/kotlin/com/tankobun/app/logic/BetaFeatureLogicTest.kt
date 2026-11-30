package com.tankobun.app.logic

import com.tankobun.core.extensions.ExtensionIndexEntry
import com.tankobun.core.model.ReadingContentKind
import com.tankobun.core.model.SourceDescriptor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BetaFeatureLogicTest {
    private fun source(packageName: String, kind: ReadingContentKind = ReadingContentKind.MANGA) =
        SourceDescriptor(id = packageName.hashCode().toLong(), name = packageName, lang = "en", packageName = packageName,
            versionName = "1.0", versionCode = 1, isNsfw = false, installed = true, contentKind = kind)

    private fun entry(packageName: String) = ExtensionIndexEntry(packageName, packageName, "$packageName.apk", "en", 1, "1.0")

    @Test fun novelSourcesAreRecognizedByKindOrPackage() {
        assertTrue(source("com.tankobun.lnreader.example").isNovelSource())
        assertTrue(source("eu.kanade.tachiyomi.novelextension.en.example").isNovelSource())
        assertTrue(source("eu.kanade.tachiyomi.extension.en.example", ReadingContentKind.NOVEL).isNovelSource())
        assertFalse(source("eu.kanade.tachiyomi.extension.en.example").isNovelSource())
    }

    @Test fun repositoryEntriesHideNovelsOnlyWhileTheBetaIsOff() {
        val manga = entry("eu.kanade.tachiyomi.extension.en.example")
        val novel = entry("eu.kanade.tachiyomi.novelextension.en.example")
        val plugin = entry("com.tankobun.lnreader.example")
        val entries = listOf(manga, novel, plugin)
        assertEquals(listOf(manga), entries.visibleForBeta(novelReaderEnabled = false))
        assertEquals(entries, entries.visibleForBeta(novelReaderEnabled = true))
    }
}

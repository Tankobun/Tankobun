package com.tankobun.app.logic

import com.tankobun.core.extensions.ExtensionIndexEntry
import com.tankobun.core.extensions.NOVEL_EXTENSION_PREFIX
import com.tankobun.core.extensions.novel.LNREADER_PACKAGE_PREFIX
import com.tankobun.core.model.ReadingContentKind
import com.tankobun.core.model.SourceDescriptor

/** Novel sources belong to the novel reader beta: LNReader plugins, novel extensions and any NovelSource. */
internal fun SourceDescriptor.isNovelSource(): Boolean =
    contentKind == ReadingContentKind.NOVEL || isNovelPackage(packageName)

internal fun ExtensionIndexEntry.isNovelExtension(): Boolean =
    lnReaderPlugin != null || isNovelPackage(packageName)

private fun isNovelPackage(packageName: String): Boolean =
    packageName.startsWith(LNREADER_PACKAGE_PREFIX) || packageName.startsWith("$NOVEL_EXTENSION_PREFIX.")

/** Repository entries the user can see and install; novel ones only while the novel reader beta is on. */
internal fun List<ExtensionIndexEntry>.visibleForBeta(novelReaderEnabled: Boolean): List<ExtensionIndexEntry> =
    if (novelReaderEnabled) this else filterNot { it.isNovelExtension() }

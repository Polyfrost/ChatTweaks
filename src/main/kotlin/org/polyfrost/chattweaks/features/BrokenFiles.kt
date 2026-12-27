package org.polyfrost.chattweaks.features

import org.polyfrost.chattweaks.ChatTweaks
import org.polyfrost.oneconfig.api.notifications.v1.NotificationType
import org.polyfrost.oneconfig.api.notifications.v1.Notifications
import org.slf4j.LoggerFactory
import java.io.IOException
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.moveTo
import kotlin.io.path.name
import kotlin.io.path.nameWithoutExtension

internal object BrokenFiles {
    private val LOGGER = LoggerFactory.getLogger(BrokenFiles::class.java)

    // when this returns false the player's file is still in place, so it must not be overwritten
    fun moveAside(file: Path, content: String, cause: Throwable): Boolean {
        LOGGER.error("Failed to read {}, resetting it", file, cause)
        val backup = generateSequence(1) { it + 1 }
            .map { file.resolveSibling("${file.nameWithoutExtension}.broken-$it.json") }
            .first { !it.exists() }
        val moved = try {
            file.moveTo(backup)
            true
        } catch (e: IOException) {
            LOGGER.error("Failed to back up {}, leaving it alone", file, e)
            false
        }
        Notifications.send(
            ChatTweaks.NAME,
            if (moved) {
                "Your $content could not be read, so a new file was created. The old one was saved as ${backup.name}."
            } else {
                "Your $content could not be read or backed up. New messages won't be saved to it."
            },
            NotificationType.ERROR,
            persistent = true
        )
        return moved
    }
}

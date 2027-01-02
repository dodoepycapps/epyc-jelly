package app.epyc.jelly.data

import org.jellyfin.sdk.api.client.extensions.displayPreferencesApi
import org.jellyfin.sdk.model.api.BaseItemDto
import java.time.ZoneId
import java.util.UUID

/**
 * Titles the viewer took out of "Continue watching" and "Next up". Jellyfin has no such notion, so
 * the list is kept with the account on the server and every device of the viewer follows it.
 *
 * Nothing is lost: the position stays, and a title comes back by itself once it is played again,
 * because each entry remembers when it was last played at the moment it was taken out.
 */
object Hidden {
	private const val PREFS_ID = "epyc-jelly-hidden"
	private const val CLIENT = "epyc-jelly"
	private const val KEY = "titles"
	private const val MAX = 300

	private var owner: UUID? = null
	private var entries: Map<UUID, Long> = emptyMap()

	val size get() = entries.size

	private fun BaseItemDto.lastPlayed(): Long =
		userData?.lastPlayedDate?.atZone(ZoneId.systemDefault())?.toEpochSecond() ?: 0L

	private fun parse(text: String?): Map<UUID, Long> = text.orEmpty().split(';').mapNotNull { part ->
		val id = runCatching { UUID.fromString(part.substringBefore('=')) }.getOrNull() ?: return@mapNotNull null
		id to (part.substringAfter('=', "").toLongOrNull() ?: return@mapNotNull null)
	}.toMap()

	/** Asks the server for the list; without an answer the last one known for this account is kept. */
	suspend fun load() {
		val userId = Jelly.session.value?.userId ?: return
		if (owner != userId) {
			owner = userId
			entries = emptyMap()
		}
		runCatching {
			val saved by Jelly.api.displayPreferencesApi.getDisplayPreferences(PREFS_ID, userId, CLIENT)
			parse(saved.customPrefs[KEY])
		}.onSuccess { if (owner == userId) entries = it }
			.onFailure { android.util.Log.w("EpycJelly", "hidden titles not read", it) }
	}

	/** Takes [item] out of both rows. Fails when the server does not answer. */
	suspend fun hide(item: BaseItemDto) {
		val userId = Jelly.session.value?.userId ?: return
		val api = Jelly.api.displayPreferencesApi
		// The card may date from before the end of the last playback: its date would bring it back at once
		val fresh = Repo.item(item.id)
		// Read again first: another device may have added titles meanwhile
		val current by api.getDisplayPreferences(PREFS_ID, userId, CLIENT)
		val all = (parse(current.customPrefs[KEY]) - item.id + (item.id to fresh.lastPlayed())).entries.toList().takeLast(MAX)
		api.updateDisplayPreferences(
			PREFS_ID, userId, CLIENT,
			current.copy(customPrefs = current.customPrefs + (KEY to all.joinToString(";") { "${it.key}=${it.value}" })),
		)
		owner = userId
		entries = all.associate { it.key to it.value }
	}

	fun shows(item: BaseItemDto): Boolean = entries[item.id] != item.lastPlayed()
}

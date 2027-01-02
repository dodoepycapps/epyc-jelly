package app.epyc.jelly.ui.screens

import app.epyc.jelly.data.counted
import app.epyc.jelly.R
import app.epyc.jelly.data.str
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.media3.exoplayer.offline.Download
import app.epyc.jelly.data.Downloads
import app.epyc.jelly.data.Repo
import app.epyc.jelly.data.Settings
import app.epyc.jelly.data.artistLine
import app.epyc.jelly.data.displaySubtitle
import app.epyc.jelly.data.displayTitle
import app.epyc.jelly.data.formatBytes
import app.epyc.jelly.data.languageFlag
import app.epyc.jelly.data.languageKey
import app.epyc.jelly.data.streams
import app.epyc.jelly.ui.DownloadTarget
import app.epyc.jelly.ui.LocalNav
import app.epyc.jelly.ui.Screen
import app.epyc.jelly.ui.components.Focusable
import app.epyc.jelly.ui.components.NetImage
import app.epyc.jelly.ui.components.Option
import app.epyc.jelly.ui.components.OptionsDialog
import app.epyc.jelly.ui.components.PillButton
import app.epyc.jelly.ui.theme.Abyss
import app.epyc.jelly.ui.theme.Edge
import app.epyc.jelly.ui.theme.LocalLayout
import app.epyc.jelly.ui.theme.T
import app.epyc.jelly.ui.theme.Type
import kotlinx.coroutines.delay
import org.jellyfin.sdk.model.api.BaseItemDto
import org.jellyfin.sdk.model.api.BaseItemKind
import org.jellyfin.sdk.model.api.MediaStreamType
import java.util.Locale

/** What "download" means for an item: itself, or every episode of the show. Null when it cannot be downloaded. */
fun downloadTargetFor(item: BaseItemDto): DownloadTarget? = when (item.type) {
	BaseItemKind.MOVIE, BaseItemKind.EPISODE, BaseItemKind.VIDEO -> DownloadTarget(item.displayTitle()) { listOf(Repo.item(item.id)) }
	BaseItemKind.SERIES -> DownloadTarget(str(R.string.whole_show, item.name.orEmpty())) {
		Repo.seasons(item.id).flatMap { season -> Repo.episodesWithTracks(item.id, season.id) }
	}
	BaseItemKind.AUDIO, BaseItemKind.MUSIC_ALBUM, BaseItemKind.MUSIC_ARTIST, BaseItemKind.PLAYLIST ->
		DownloadTarget(item.name.orEmpty()) { Repo.tracksOf(item) }
	else -> null
}

/** Every episode of the season an episode belongs to. */
fun seasonDownloadTarget(episode: BaseItemDto): DownloadTarget? {
	val series = episode.seriesId ?: return null
	val season = episode.seasonId ?: return null
	return DownloadTarget("${episode.seriesName.orEmpty()} · ${episode.seasonName ?: str(R.string.season_word)}") { Repo.episodesWithTracks(series, season) }
}

private fun BaseItemDto.spokenLanguages(): Set<String> =
	streams().filter { it.type == MediaStreamType.AUDIO }.mapNotNullTo(LinkedHashSet()) { languageKey(it.language) }

/** Language the server would play by default. */
private fun BaseItemDto.defaultLanguage(): String? {
	val audio = streams().filter { it.type == MediaStreamType.AUDIO }
	val index = mediaSources?.firstOrNull()?.defaultAudioStreamIndex
	return languageKey((audio.firstOrNull { it.index == index } ?: audio.firstOrNull { it.isDefault } ?: audio.firstOrNull())?.language)
}

/**
 * Asks for the quality, with the room each choice takes, then for the audio language when there are
 * several (a converted file only carries one), and queues the download.
 */
@Composable
fun DownloadDialog(target: DownloadTarget) {
	val nav = LocalNav.current
	var items by remember(target) { mutableStateOf<List<BaseItemDto>?>(null) }
	var failed by remember(target) { mutableStateOf(false) }
	LaunchedEffect(target) {
		runCatching { target.load() }
			.onSuccess { loaded -> items = loaded.filter { Downloads.find(it.id) == null } }
			.onFailure { failed = true }
	}
	// Progress shows in the notifications: on recent Android versions that needs the viewer's permission
	val askNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}

	var picked by remember(target) { mutableStateOf<Downloads.Quality?>(null) }

	val list = items
	val count = list?.size ?: 0
	val subtitle = when {
		failed -> str(R.string.could_not_reach_the_server)
		list == null -> str(R.string.preparing)
		count == 0 -> str(R.string.already_downloaded)
		count == 1 -> if (Settings.downloadWifiOnly) str(R.string.on_wi_fi_only_can_be_changed) else str(R.string.on_any_network)
		else -> if (list.all { it.type == BaseItemKind.AUDIO }) str(R.string.count_tracks, count) else str(R.string.count_episodes, count)
	}
	// Every language spoken in at least one of the titles, with the number of titles that have it
	val languages = remember(list) { list.orEmpty().flatMap { it.spokenLanguages() }.groupingBy { it }.eachCount() }

	fun start(quality: Downloads.Quality, language: String?) {
		Settings.saveDownloadQuality(quality.label)
		if (language != null) Settings.saveDownloadLanguage(language)
		Downloads.enqueue(list.orEmpty(), quality, language)
		if (Build.VERSION.SDK_INT >= 33) askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
		app.epyc.jelly.data.SyncPlay.notice = if (count == 1) str(R.string.download_added) else str(R.string.downloads_added, count)
		nav.downloadTarget = null
	}

	picked?.let { quality ->
		val suggested = listOf(Settings.downloadLanguage, languageKey(Settings.audioLanguage), languageKey(Locale.getDefault().language), list?.firstOrNull()?.defaultLanguage())
			.firstOrNull { it in languages }
		OptionsDialog(
			title = str(R.string.download_language),
			subtitle = if (quality.kbps == null) str(R.string.download_language_first) else str(R.string.download_language_only),
			options = Settings.orderByLanguage(languages.keys.toList(), { it }, { it }).map { language ->
				val having = languages.getValue(language)
				Option(
					label = Locale(language).getDisplayLanguage(Locale.getDefault()).replaceFirstChar { it.uppercase() },
					selected = language == suggested,
					detail = if (having < count) str(R.string.language_in_episodes, having, count) else null,
				) { start(quality, language) }
			},
			onDismiss = { picked = null },
		)
		return
	}

	val music = !list.isNullOrEmpty() && list.all { it.type == BaseItemKind.AUDIO }
	val options = if (list.isNullOrEmpty()) listOf(Option(str(R.string.close)) { nav.downloadTarget = null }) else if (music) listOf(
		// Music is kept as it is: nothing to choose
		Option(if (count == 1) str(R.string.download_this_title) else str(R.string.download_the_titles, count), Icons.Rounded.Download, detail = str(R.string.original_files_no_loss_of_quality)) {
			Downloads.enqueue(list, Downloads.qualities.first())
			if (Build.VERSION.SDK_INT >= 33) askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
			app.epyc.jelly.data.SyncPlay.notice = if (count == 1) str(R.string.download_added) else str(R.string.downloads_added, count)
			nav.downloadTarget = null
		},
		Option(str(R.string.cancel)) { nav.downloadTarget = null },
	) else Downloads.qualities.map { quality ->
		val size = list.sumOf { Downloads.estimate(it, quality) }
		Option(
			label = quality.label,
			icon = Icons.Rounded.Download,
			selected = quality.label == Settings.downloadQuality,
			detail = when {
				size > 0 -> str(R.string.about_size, formatBytes(size)) + if (quality.kbps == null) str(R.string.file_as_it_is) else str(R.string.converted_by_the_server)
				quality.kbps == null -> str(R.string.file_as_it_is_the_best_quality)
				else -> str(R.string.converted_by_the_server_smaller)
			},
		) {
			if (languages.size > 1) picked = quality else start(quality, null)
		}
	}
	OptionsDialog(title = str(R.string.download), subtitle = "${target.title} — $subtitle", options = options, onDismiss = { nav.downloadTarget = null })
}

/** Everything kept on the device: what is ready, what is coming, and the room it takes. */
@Composable
fun DownloadsScreen() {
	val nav = LocalNav.current
	val compact = LocalLayout.current.compact
	var selected by remember { mutableStateOf<Downloads.Entry?>(null) }
	var confirmClear by remember { mutableStateOf(false) }
	// Progress is read from the download database while the list is on screen
	LaunchedEffect(Unit) {
		while (true) {
			Downloads.refresh()
			delay(1000)
		}
	}
	val entries = Downloads.entries
	val context = androidx.compose.ui.platform.LocalContext.current
	fun playDownload(entry: Downloads.Entry) {
		if (entry.meta.item.type != BaseItemKind.AUDIO) {
			nav.push(Screen.Player(entry.id))
			return
		}
		// The album goes on with what else of it is on the device
		val album = Downloads.entries
			.filter { it.complete && it.meta.item.type == BaseItemKind.AUDIO && it.meta.item.albumId == entry.meta.item.albumId }
			.map { it.meta.item }
			.sortedWith(compareBy({ it.parentIndexNumber ?: 0 }, { it.indexNumber ?: 0 }))
		app.epyc.jelly.data.Music.play(context, album, album.indexOfFirst { it.id == entry.id }.coerceAtLeast(0))
		nav.push(Screen.Music)
	}

	Box(Modifier.fillMaxSize()) {
		AuroraBackground()
		LazyColumn(
			verticalArrangement = Arrangement.spacedBy(10.dp),
			contentPadding = PaddingValues(horizontal = Edge, vertical = if (compact) 16.dp else 36.dp),
			modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
		) {
			item {
				Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
					T(str(R.string.downloads), style = if (compact) Type.Title else Type.Display)
					T(
						str(R.string.storage_used_free, formatBytes(Downloads.usedBytes).replace("—", formatBytes(1_000_000L).replace("1", "0")), formatBytes(Downloads.freeBytes())),
						color = Abyss.TextDim,
					)
					Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
						PillButton(
							text = if (Settings.downloadWifiOnly) str(R.string.wi_fi_only) else str(R.string.any_network),
							icon = Icons.Rounded.Wifi,
							focusKey = "dl-wifi",
							autoFocus = entries.isEmpty(),
							onClick = {
								Settings.saveDownloadWifiOnly(!Settings.downloadWifiOnly)
								Downloads.applyNetworkSetting()
							},
						)
						if (entries.isNotEmpty()) PillButton(str(R.string.delete_everything_2), icon = Icons.Rounded.Delete, focusKey = "dl-clear", onClick = { confirmClear = true })
					}
				}
			}
			if (Downloads.preparing > 0) item {
				T(counted(Downloads.preparing, R.string.preparing_one_download, R.string.preparing_downloads), color = Abyss.TextDim)
			}
			if (entries.isEmpty() && Downloads.preparing == 0) item {
				T(
					str(R.string.nothing_here_yet_from_the_page_of_a_film_or),
					color = Abyss.TextDim,
					modifier = Modifier.padding(top = 24.dp),
				)
			}
			items(entries, key = { it.id }) { entry ->
				DownloadRow(entry, compact, autoFocus = entry == entries.first(), onMenu = { selected = entry }) {
					if (entry.complete) playDownload(entry) else selected = entry
				}
			}
		}
	}

	// Long press or OK on an unfinished one: what can be done with it
	selected?.let { stale ->
		val entry = entries.firstOrNull { it.id == stale.id }
		if (entry == null) selected = null else OptionsDialog(
			title = entry.meta.item.displayTitle(),
			subtitle = entry.meta.item.displaySubtitle(),
			options = buildList {
				if (entry.complete) add(Option(str(R.string.play), Icons.Rounded.PlayArrow) {
					selected = null
					playDownload(entry)
				})
				if (entry.failed) add(Option(str(R.string.try_again), Icons.Rounded.Refresh) {
					Downloads.retry(entry)
					selected = null
				})
				if (entry.paused) add(Option(str(R.string.resume), Icons.Rounded.Download) {
					Downloads.resume(entry)
					selected = null
				})
				if (!entry.complete && !entry.paused && !entry.failed) add(Option(str(R.string.pause), Icons.Rounded.Pause) {
					Downloads.pause(entry)
					selected = null
				})
				add(Option(str(R.string.delete), Icons.Rounded.Delete) {
					Downloads.remove(entry)
					selected = null
				})
			},
			onDismiss = { selected = null },
		)
	}

	if (confirmClear) OptionsDialog(
		title = str(R.string.delete_everything),
		subtitle = str(R.string.downloads_will_be_removed, entries.size),
		options = listOf(
			Option(str(R.string.cancel)) { confirmClear = false },
			Option(str(R.string.delete_everything_2), Icons.Rounded.Delete) {
				Downloads.removeAll()
				confirmClear = false
			},
		),
		onDismiss = { confirmClear = false },
	)
}

@Composable
private fun DownloadRow(entry: Downloads.Entry, compact: Boolean, autoFocus: Boolean, onMenu: () -> Unit, onClick: () -> Unit) {
	val item = entry.meta.item
	val state = when (entry.download.state) {
		Download.STATE_COMPLETED -> str(R.string.ready_size, formatBytes(entry.bytes))
		Download.STATE_DOWNLOADING -> str(R.string.downloading_progress, entry.percent.toInt(), formatBytes(entry.bytes), formatBytes(entry.expectedBytes))
		Download.STATE_STOPPED -> str(R.string.paused_progress, entry.percent.toInt())
		Download.STATE_FAILED -> str(R.string.failed_press_to_try_again)
		else -> if (Settings.downloadWifiOnly) str(R.string.waiting_wi_fi_only) else str(R.string.waiting)
	}
	Focusable(
		onClick = onClick,
		onLongClick = onMenu,
		shape = Abyss.CardShape,
		scale = 1.01f,
		focusKey = "dl-${entry.id}",
		autoFocus = autoFocus,
		modifier = Modifier.fillMaxWidth(),
	) { _ ->
		Row(
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(14.dp),
			modifier = Modifier.fillMaxWidth().background(Abyss.Glass).padding(10.dp),
		) {
			NetImage(
				entry.meta.landscape ?: entry.meta.poster,
				if (item.type == BaseItemKind.AUDIO) Modifier.width(if (compact) 64.dp else 94.dp).aspectRatio(1f).clip(RoundedCornerShape(10.dp)).background(Abyss.BackgroundRaised)
				else Modifier.width(if (compact) 112.dp else 168.dp).aspectRatio(16f / 9f).clip(RoundedCornerShape(10.dp)).background(Abyss.BackgroundRaised),
			)
			Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
				T(if (item.type == BaseItemKind.AUDIO) item.name.orEmpty() else item.displayTitle(), style = Type.BodyStrong, maxLines = 1)
				(if (item.type == BaseItemKind.AUDIO) listOfNotNull(item.artistLine(), item.album).joinToString(" — ").ifBlank { null } else item.displaySubtitle())
					?.let { T(it, style = Type.Label, color = Abyss.TextDim, maxLines = 1) }
				// The one language inside a converted file
				val spoken = if (entry.meta.converted) languageFlag(entry.meta.source.mediaStreams?.firstOrNull { it.index == entry.meta.audioIndex }?.language) else null
				T(listOfNotNull(entry.meta.quality, spoken, state).joinToString(" · "), style = Type.Label, color = if (entry.failed) Abyss.Heart else Abyss.TextDim, maxLines = 1)
				if (!entry.complete) Box(Modifier.fillMaxWidth().padding(top = 3.dp).height(4.dp).clip(Abyss.PillShape).background(Abyss.ProgressTrack)) {
					Box(Modifier.fillMaxWidth(entry.percent / 100f).height(4.dp).background(Abyss.Progress))
				}
			}
		}
	}
}

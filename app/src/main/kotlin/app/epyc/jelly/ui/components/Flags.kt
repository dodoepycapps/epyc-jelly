package app.epyc.jelly.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import app.epyc.jelly.data.languageFlag
import app.epyc.jelly.data.languageFlagCountry
import app.epyc.jelly.ui.theme.Abyss
import app.epyc.jelly.ui.theme.T
import app.epyc.jelly.ui.theme.Type

/**
 * A language as a small flat flag: plain bands and crosses, no waving emoji. A language without a
 * drawn flag shows its short code in a thin frame instead.
 */
@Composable
fun LanguageFlag(language: String, modifier: Modifier = Modifier) {
	val country = languageFlagCountry(language)
	val shape = RoundedCornerShape(3.dp)
	if (country != null && country in drawn) {
		Canvas(
			modifier
				.size(width = 21.dp, height = 14.dp)
				.clip(shape)
				.border(0.6.dp, Color(0x33FFFFFF), shape)
		) { drawFlag(country) }
	} else {
		Box(
			modifier
				.clip(shape)
				.border(1.dp, Abyss.TextDim, shape)
				.padding(horizontal = 4.dp, vertical = 0.dp)
		) {
			T(languageFlag(language).orEmpty(), style = Type.Caption, color = Abyss.Text, maxLines = 1)
		}
	}
}

private fun c(hex: Long) = Color(0xFF000000 or hex)

private val White = c(0xFFFFFF)
private val Red = c(0xD52B1E)
private val Blue = c(0x0B3D91)

private val drawn = setOf(
	"FR", "IT", "RO", "IE", "DE", "NL", "RU", "HU", "BG", "UA", "ES", "PL", "ID", "AT",
	"GB", "JP", "KR", "CN", "SE", "DK", "NO", "FI", "CZ", "GR", "IL", "TR", "IN", "PT", "SA", "VN", "TH", "SK", "HR",
)

private fun DrawScope.vertical(vararg colors: Int) {
	val w = size.width / colors.size
	colors.forEachIndexed { i, color -> drawRect(c(color.toLong()), Offset(i * w, 0f), Size(w + 0.5f, size.height)) }
}

private fun DrawScope.horizontal(vararg colors: Int) {
	val h = size.height / colors.size
	colors.forEachIndexed { i, color -> drawRect(c(color.toLong()), Offset(0f, i * h), Size(size.width, h + 0.5f)) }
}

/** Nordic cross, its upright a third of the way in. */
private fun DrawScope.nordic(field: Color, cross: Color, inner: Color? = null) {
	drawRect(field)
	val x = size.width * 0.36f
	val y = size.height / 2
	val t = size.height * 0.26f
	drawRect(cross, Offset(x - t / 2, 0f), Size(t, size.height))
	drawRect(cross, Offset(0f, y - t / 2), Size(size.width, t))
	if (inner != null) {
		val ti = t * 0.5f
		drawRect(inner, Offset(x - ti / 2, 0f), Size(ti, size.height))
		drawRect(inner, Offset(0f, y - ti / 2), Size(size.width, ti))
	}
}

private fun DrawScope.disc(color: Color, radius: Float, center: Offset = this.center) = drawCircle(color, radius, center)

private fun DrawScope.drawFlag(country: String) {
	val w = size.width
	val h = size.height
	when (country) {
		"FR" -> vertical(0x0055A4, 0xFFFFFF, 0xEF4135)
		"IT" -> vertical(0x009246, 0xFFFFFF, 0xCE2B37)
		"RO" -> vertical(0x002B7F, 0xFCD116, 0xCE1126)
		"IE" -> vertical(0x169B62, 0xFFFFFF, 0xFF883E)
		"DE" -> horizontal(0x000000, 0xDD0000, 0xFFCE00)
		"NL" -> horizontal(0xAE1C28, 0xFFFFFF, 0x21468B)
		"RU" -> horizontal(0xFFFFFF, 0x0039A6, 0xD52B1E)
		"HU" -> horizontal(0xCE2939, 0xFFFFFF, 0x477050)
		"BG" -> horizontal(0xFFFFFF, 0x00966E, 0xD62612)
		"AT" -> horizontal(0xED2939, 0xFFFFFF, 0xED2939)
		"UA" -> horizontal(0x0057B7, 0xFFD700)
		"PL" -> horizontal(0xFFFFFF, 0xDC143C)
		"ID" -> horizontal(0xCE1126, 0xFFFFFF)
		"SK", "HR" -> horizontal(0xFFFFFF, 0x0B4EA2, 0xEE1C25)
		"ES" -> {
			drawRect(c(0xAA151B))
			drawRect(c(0xF1BF00), Offset(0f, h / 4), Size(w, h / 2))
		}
		"TH" -> {
			horizontal(0xA51931, 0xFFFFFF, 0x2D2A4A, 0x2D2A4A, 0xFFFFFF, 0xA51931)
		}
		"PT" -> {
			drawRect(c(0xDA291C))
			drawRect(c(0x046A38), size = Size(w * 0.4f, h))
			disc(c(0xFFE900), h * 0.2f, Offset(w * 0.4f, h / 2))
		}
		"GR" -> {
			horizontal(0x0D5EAF, 0xFFFFFF, 0x0D5EAF, 0xFFFFFF, 0x0D5EAF, 0xFFFFFF, 0x0D5EAF, 0xFFFFFF, 0x0D5EAF)
			val s = h * 5 / 9
			drawRect(c(0x0D5EAF), size = Size(s, s))
			drawRect(White, Offset(s * 0.4f, 0f), Size(s * 0.2f, s))
			drawRect(White, Offset(0f, s * 0.4f), Size(s, s * 0.2f))
		}
		"CZ" -> {
			horizontal(0xFFFFFF, 0xD7141A)
			val path = androidx.compose.ui.graphics.Path().apply {
				moveTo(0f, 0f); lineTo(w * 0.5f, h / 2); lineTo(0f, h); close()
			}
			drawPath(path, c(0x11457E))
		}
		"SE" -> nordic(c(0x006AA7), c(0xFECC02))
		"DK" -> nordic(c(0xC8102E), White)
		"FI" -> nordic(White, c(0x002F6C))
		"NO" -> nordic(c(0xBA0C2F), White, c(0x00205B))
		"GB" -> {
			drawRect(c(0x012169))
			val stroke = h * 0.2f
			drawLine(White, Offset(0f, 0f), Offset(w, h), stroke)
			drawLine(White, Offset(w, 0f), Offset(0f, h), stroke)
			drawLine(c(0xC8102E), Offset(0f, 0f), Offset(w, h), stroke * 0.4f)
			drawLine(c(0xC8102E), Offset(w, 0f), Offset(0f, h), stroke * 0.4f)
			val t = h * 0.32f
			drawRect(White, Offset(w / 2 - t / 2, 0f), Size(t, h))
			drawRect(White, Offset(0f, h / 2 - t / 2), Size(w, t))
			val r = h * 0.18f
			drawRect(c(0xC8102E), Offset(w / 2 - r / 2, 0f), Size(r, h))
			drawRect(c(0xC8102E), Offset(0f, h / 2 - r / 2), Size(w, r))
		}
		"JP" -> {
			drawRect(White)
			disc(c(0xBC002D), h * 0.3f)
		}
		"KR" -> {
			drawRect(White)
			disc(c(0xCD2E3A), h * 0.26f)
			drawArc(c(0x0047A0), 0f, 180f, true, Offset(center.x - h * 0.26f, center.y - h * 0.26f), Size(h * 0.52f, h * 0.52f))
		}
		"CN" -> {
			drawRect(c(0xEE1C25))
			disc(c(0xFFFF00), h * 0.15f, Offset(w * 0.2f, h * 0.3f))
		}
		"VN" -> {
			drawRect(c(0xDA251D))
			disc(c(0xFFFF00), h * 0.24f)
		}
		"TR" -> {
			drawRect(c(0xE30A17))
			disc(White, h * 0.25f, Offset(w * 0.38f, h / 2))
			disc(c(0xE30A17), h * 0.2f, Offset(w * 0.43f, h / 2))
		}
		"IL" -> {
			drawRect(White)
			drawRect(Blue, Offset(0f, h * 0.12f), Size(w, h * 0.14f))
			drawRect(Blue, Offset(0f, h * 0.74f), Size(w, h * 0.14f))
		}
		"IN" -> {
			horizontal(0xFF9933, 0xFFFFFF, 0x138808)
			disc(c(0x000080), h * 0.1f)
		}
		"SA" -> {
			drawRect(c(0x006C35))
			drawRect(White, Offset(w * 0.25f, h * 0.62f), Size(w * 0.5f, h * 0.07f))
		}
		else -> drawRect(Red)
	}
}

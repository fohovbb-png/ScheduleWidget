package com.example.mywidgetapp

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.WallpaperManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.net.Uri
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

data class LessonItem(
    val id: String,
    val day: Int,
    val startMin: Int,
    val endMin: Int,
    val title: String,
    val place: String,
    val isTraining: Boolean
)

data class TestItem(
    val id: String,
    val dateStr: String,
    val subject: String,
    val type: String
)

data class WidgetConfig(
    val bgColor: Int = 0xFF343434.toInt(),
    val textColor: Int = 0xFFC8C8C8.toInt(),
    val showProgress: Boolean = true,
    val showRemaining: Boolean = true,
    val showNext: Boolean = true,
    val showPlace: Boolean = true,
    val widgetStyle: Int = 0,             // 0 = Классический, 1 = Сплит, 2 = Material You
    val colorSource: Int = 0,             // 0 = Свой цвет, 1 = Система, 2 = Из обоев
    val expressiveShapes: Boolean = true,
    val shapePreset: Int = 2,
    val appThemeMode: Int = 0,
    val lang: String = "ru",
    val onboardingDone: Boolean = false,
    val githubHandle: String = "fohovbb-png",
    val hasBgImage: Boolean = false,
    val bgBlur: Int = 0,
    val bgDim: Float = 0.35f
)

data class ResolvedPalette(
    val bg: Int,
    val text: Int,
    val accent: Int
)

fun subjectsMatch(lessonTitle: String, testSubject: String): Boolean {
    val a = lessonTitle.trim().lowercase()
    val b = testSubject.trim().lowercase()
    if (a.isEmpty() || b.isEmpty()) return false
    return a == b || a.contains(b) || b.contains(a)
}

fun resolveWidgetColors(ctx: Context, cfg: WidgetConfig): ResolvedPalette {
    if (cfg.colorSource == 1 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        return try {
            val sysBg = ContextCompat.getColor(ctx, android.R.color.system_accent1_900)
            val sysText = ContextCompat.getColor(ctx, android.R.color.system_accent1_100)
            val sysAccent = ContextCompat.getColor(ctx, android.R.color.system_accent1_300)
            ResolvedPalette(bg = sysBg, text = sysText, accent = sysAccent)
        } catch (_: Exception) {
            ResolvedPalette(bg = cfg.bgColor, text = cfg.textColor, accent = cfg.bgColor)
        }
    }

    if (cfg.colorSource == 2 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
        try {
            val wm = WallpaperManager.getInstance(ctx)
            val wc = wm.getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
            if (wc != null) {
                val primary = wc.primaryColor.toArgb()
                val secondary = wc.secondaryColor?.toArgb() ?: primary
                val hsl = FloatArray(3)
                ColorUtils.colorToHSL(primary, hsl)
                hsl[1] = hsl[1].coerceIn(0.28f, 0.72f)
                hsl[2] = 0.17f
                val wallBg = ColorUtils.HSLToColor(hsl)

                hsl[2] = 0.90f
                val wallText = ColorUtils.HSLToColor(hsl)

                val accHsl = FloatArray(3)
                ColorUtils.colorToHSL(secondary, accHsl)
                accHsl[1] = accHsl[1].coerceIn(0.45f, 0.85f)
                accHsl[2] = 0.58f
                val wallAccent = ColorUtils.HSLToColor(accHsl)

                return ResolvedPalette(bg = wallBg, text = wallText, accent = wallAccent)
            }
        } catch (_: Exception) {
        }
    }

    return ResolvedPalette(bg = cfg.bgColor, text = cfg.textColor, accent = cfg.bgColor)
}

fun createMaterialShapePath(w: Float, h: Float, preset: Int, horizontalStretch: Boolean = false): Path {
    val path = Path()
    val cx = w / 2f
    val cy = h / 2f

    when (preset) {
        0 -> {
            val steps = 100
            val rx = w * 0.45f
            val ry = h * 0.45f
            for (i in 0..steps) {
                val t = (i.toDouble() / steps) * 2.0 * PI
                val wave = 1.0 + 0.09 * cos(8.0 * t)
                val x = cx + (rx * wave * cos(t)).toFloat()
                val y = cy + (ry * wave * sin(t)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
        }
        1 -> {
            val steps = 120
            val rx = w * 0.46f
            val ry = h * 0.46f
            for (i in 0..steps) {
                val t = (i.toDouble() / steps) * 2.0 * PI
                val wave = 1.0 + 0.065 * cos(12.0 * t)
                val x = cx + (rx * wave * cos(t)).toFloat()
                val y = cy + (ry * wave * sin(t)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
        }
        3 -> {
            val steps = 100
            val rx = w * 0.42f
            val ry = h * 0.42f
            for (i in 0..steps) {
                val t = (i.toDouble() / steps) * 2.0 * PI
                val wave = 1.0 + 0.16 * cos(4.0 * t)
                val x = cx + (rx * wave * cos(t)).toFloat()
                val y = cy + (ry * wave * sin(t)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
        }
        4 -> {
            val steps = 100
            val rx = w * 0.43f
            val ry = h * 0.43f
            for (i in 0..steps) {
                val t = (i.toDouble() / steps) * 2.0 * PI
                val wave = 1.0 + 0.13 * cos(6.0 * t)
                val x = cx + (rx * wave * cos(t)).toFloat()
                val y = cy + (ry * wave * sin(t)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
        }
        5 -> {
            val pts = arrayOf(
                floatArrayOf(cx, 1f),
                floatArrayOf(w - 1f, cy),
                floatArrayOf(cx, h - 1f),
                floatArrayOf(1f, cy)
            )
            addRoundedPolygon(path, pts, min(w, h) * 0.18f)
        }
        6 -> {
            val steps = 80
            val rx = w * 0.48f
            val ry = h * 0.48f
            val n = 3.6
            for (i in 0..steps) {
                val t = (i.toDouble() / steps) * 2.0 * PI
                val ct = cos(t)
                val st = sin(t)
                val x = cx + (rx * sign(ct) * abs(ct).pow(2.0 / n)).toFloat()
                val y = cy + (ry * sign(st) * abs(st).pow(2.0 / n)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
        }
        7 -> {
            val rTop = w * 0.48f
            val rBot = min(w, h) * 0.18f
            val rect = RectF(1f, 1f, w - 1f, h - 1f)
            path.addRoundRect(
                rect,
                floatArrayOf(rTop, rTop, rTop, rTop, rBot, rBot, rBot, rBot),
                Path.Direction.CW
            )
        }
        else -> {
            val pts = if (horizontalStretch) {
                val insetX = min(h * 0.34f, w * 0.16f)
                arrayOf(
                    floatArrayOf(insetX, 1f),
                    floatArrayOf(w - insetX, 1f),
                    floatArrayOf(w - 1f, cy),
                    floatArrayOf(w - insetX, h - 1f),
                    floatArrayOf(insetX, h - 1f),
                    floatArrayOf(1f, cy)
                )
            } else {
                val insetY = h * 0.24f
                arrayOf(
                    floatArrayOf(cx, 1f),
                    floatArrayOf(w - 1f, insetY),
                    floatArrayOf(w - 1f, h - insetY),
                    floatArrayOf(cx, h - 1f),
                    floatArrayOf(1f, h - insetY),
                    floatArrayOf(1f, insetY)
                )
            }
            addRoundedPolygon(path, pts, min(w, h) * 0.14f)
        }
    }
    return path
}

private fun addRoundedPolygon(path: Path, pts: Array<FloatArray>, radius: Float) {
    for (i in pts.indices) {
        val prev = pts[(i + pts.size - 1) % pts.size]
        val curr = pts[i]
        val next = pts[(i + 1) % pts.size]
        val v1x = prev[0] - curr[0]
        val v1y = prev[1] - curr[1]
        val l1 = hypot(v1x, v1y).coerceAtLeast(1f)
        val v2x = next[0] - curr[0]
        val v2y = next[1] - curr[1]
        val l2 = hypot(v2x, v2y).coerceAtLeast(1f)
        val d1 = min(radius, l1 * 0.35f)
        val d2 = min(radius, l2 * 0.35f)
        val p1x = curr[0] + v1x / l1 * d1
        val p1y = curr[1] + v1y / l1 * d1
        val p2x = curr[0] + v2x / l2 * d2
        val p2y = curr[1] + v2y / l2 * d2
        if (i == 0) path.moveTo(p1x, p1y) else path.lineTo(p1x, p1y)
        path.quadTo(curr[0], curr[1], p2x, p2y)
    }
    path.close()
}
fun buildExpressiveShapeBitmap(widthPx: Int, heightPx: Int, fillColor: Int, preset: Int, horizontalStretch: Boolean = false): Bitmap {
    val bmp = Bitmap.createBitmap(widthPx.coerceAtLeast(16), heightPx.coerceAtLeast(16), Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fillColor }
    val path = createMaterialShapePath(bmp.width.toFloat(), bmp.height.toFloat(), preset, horizontalStretch)
    canvas.drawPath(path, paint)
    return bmp
}
fun buildProgressBitmap(
    progress: Float,
    activeColor: Int,
    trackColor: Int,
    wavy: Boolean,
    widthPx: Int = 560,
    heightPx: Int = 26
): Bitmap {
    val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val cy = heightPx / 2f
    val padX = 10f
    val usableW = widthPx - padX * 2f
    val p = progress.coerceIn(0.05f, 1f)
    val activeEndX = padX + usableW * p
    if (activeEndX < widthPx - padX) {
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = trackColor
            style = Paint.Style.STROKE
            strokeWidth = if (wavy) 6f else 8f
            strokeCap = Paint.Cap.ROUND
        }
        val startTrack = if (wavy) (activeEndX + 10f).coerceAtMost(widthPx - padX) else padX
        canvas.drawLine(startTrack, cy, widthPx - padX, cy, trackPaint)
    }
    val activePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = activeColor
        style = Paint.Style.STROKE
        strokeWidth = if (wavy) 7.5f else 8.5f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    if (wavy) {
        val wavePath = Path()
        val amp = heightPx * 0.28f
        val wavelength = 36f
        var x = padX
        var first = true
        while (x <= activeEndX) {
            val y = cy + amp * sin(((x - padX) / wavelength) * 2.0 * PI).toFloat()
            if (first) {
                wavePath.moveTo(x, y)
                first = false
            } else {
                wavePath.lineTo(x, y)
            }
            x += 2f
        }
        canvas.drawPath(wavePath, activePaint)
    } else {
        canvas.drawLine(padX, cy, activeEndX, cy, activePaint)
    }
    return bmp
}
object ScheduleStore {
    private const val PREF = "schedule_prefs"
    fun loadLessonsJson(ctx: Context): JSONArray {
        val raw = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString("lessons", "[]") ?: "[]"
        val arr = JSONArray(raw)
        val items = Array(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            LessonItem(
                id = o.getString("id"),
                day = o.getInt("day"),
                startMin = o.getInt("startMin"),
                endMin = o.getInt("endMin"),
                title = o.getString("title"),
                place = o.optString("place", ""),
                isTraining = o.optBoolean("isTraining", false)
            )
        }
        val sorted = items.sortedWith(compareBy({ it.day }, { it.startMin }))
        val res = JSONArray()
        sorted.forEach {
            res.put(JSONObject().apply {
                put("id", it.id)
                put("day", it.day)
                put("startMin", it.startMin)
                put("endMin", it.endMin)
                put("title", it.title)
                put("place", it.place)
                put("isTraining", it.isTraining)
            })
        }
        return res
    }
    fun saveLessonsJson(ctx: Context, arr: JSONArray) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString("lessons", arr.toString()).apply()
        triggerWidgetUpdate(ctx)
        scheduleNextExactUpdate(ctx)
    }
    fun loadTestsJson(ctx: Context): JSONArray {
        val raw = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString("tests", "[]") ?: "[]"
        return JSONArray(raw)
    }
    fun saveTestsJson(ctx: Context, arr: JSONArray) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString("tests", arr.toString()).apply()
        triggerWidgetUpdate(ctx)
    }
    fun loadConfig(ctx: Context): WidgetConfig {
        val p = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        return WidgetConfig(
            bgColor = p.getInt("bgColor", 0xFF343434.toInt()),
            textColor = p.getInt("textColor", 0xFFC8C8C8.toInt()),
            showProgress = p.getBoolean("showProgress", true),
            showRemaining = p.getBoolean("showRemaining", true),
            showNext = p.getBoolean("showNext", true),
            showPlace = p.getBoolean("showPlace", true),
            widgetStyle = p.getInt("widgetStyle", 0).coerceIn(0, 2),
            colorSource = p.getInt("colorSource", 0),
            expressiveShapes = p.getBoolean("expressiveShapes", true),
            shapePreset = p.getInt("shapePreset", 2).coerceIn(0, 7),
            appThemeMode = p.getInt("appThemeMode", 0).coerceIn(0, 3),
            lang = p.getString("lang", "ru") ?: "ru",
            onboardingDone = p.getBoolean("onboardingDone", false),
            githubHandle = p.getString("githubHandle", "fohovbb-png") ?: "fohovbb-png",
            hasBgImage = p.getBoolean("hasBgImage", false) && renderedBgFile(ctx).exists(),
            bgBlur = p.getInt("bgBlur", 0),
            bgDim = p.getFloat("bgDim", 0.35f)
        )
    }
    fun saveConfig(ctx: Context, cfg: WidgetConfig) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
            .putInt("bgColor", cfg.bgColor)
            .putInt("textColor", cfg.textColor)
            .putBoolean("showProgress", cfg.showProgress)
            .putBoolean("showRemaining", cfg.showRemaining)
            .putBoolean("showNext", cfg.showNext)
            .putBoolean("showPlace", cfg.showPlace)
            .putInt("widgetStyle", cfg.widgetStyle.coerceIn(0, 2))
            .putInt("colorSource", cfg.colorSource)
            .putBoolean("expressiveShapes", cfg.expressiveShapes)
            .putInt("shapePreset", cfg.shapePreset)
            .putInt("appThemeMode", cfg.appThemeMode)
            .putString("lang", cfg.lang)
            .putBoolean("onboardingDone", cfg.onboardingDone)
            .putString("githubHandle", cfg.githubHandle)
            .putBoolean("hasBgImage", cfg.hasBgImage)
            .putInt("bgBlur", cfg.bgBlur)
            .putFloat("bgDim", cfg.bgDim)
            .apply()
        triggerWidgetUpdate(ctx)
    }
    fun rawBgFile(ctx: Context): File = File(ctx.filesDir, "widget_bg_raw.jpg")
    fun renderedBgFile(ctx: Context): File = File(ctx.filesDir, "widget_bg_rendered.png")
    fun importBgImage(ctx: Context, uri: Uri, cfg: WidgetConfig): WidgetConfig {
        val input = ctx.contentResolver.openInputStream(uri) ?: return cfg
        val src = BitmapFactory.decodeStream(input) ?: return cfg
        val targetW = 800
        val scale = targetW.toFloat() / src.width.coerceAtLeast(1)
        val targetH = (src.height * scale).toInt().coerceIn(200, 800)
        val scaled = Bitmap.createScaledBitmap(src, targetW, targetH, true)
        rawBgFile(ctx).outputStream().use { out ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        val updated = cfg.copy(hasBgImage = true)
        rebuildBgCache(ctx, updated)
        saveConfig(ctx, updated)
        return updated
    }
    fun clearBgImage(ctx: Context, cfg: WidgetConfig): WidgetConfig {
        rawBgFile(ctx).delete()
        renderedBgFile(ctx).delete()
        val updated = cfg.copy(hasBgImage = false)
        saveConfig(ctx, updated)
        return updated
    }
    fun rebuildBgCache(ctx: Context, cfg: WidgetConfig) {
        val raw = rawBgFile(ctx)
        if (!cfg.hasBgImage || !raw.exists()) return
        val base = BitmapFactory.decodeFile(raw.absolutePath) ?: return
        val blurred = if (cfg.bgBlur > 0) fastBlur(base, cfg.bgBlur) else base.copy(Bitmap.Config.ARGB_8888, true)
        val outBmp = Bitmap.createBitmap(blurred.width, blurred.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(outBmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rect = Rect(0, 0, blurred.width, blurred.height)
        val rectF = RectF(rect)
        val radius = 44f
        canvas.drawRoundRect(rectF, radius, radius, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(blurred, rect, rect, paint)
        if (cfg.bgDim > 0.01f) {
            paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP)
            paint.color = android.graphics.Color.argb((cfg.bgDim * 255).toInt().coerceIn(0, 230), 0, 0, 0)
            canvas.drawRect(rectF, paint)
        }
        renderedBgFile(ctx).outputStream().use { out ->
            outBmp.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
    }
    private fun fastBlur(sentBitmap: Bitmap, radius: Int): Bitmap {
        val bitmap = sentBitmap.copy(Bitmap.Config.ARGB_8888, true)
        if (radius < 1) return bitmap
        val w = bitmap.width
        val h = bitmap.height
        val pix = IntArray(w * h)
        bitmap.getPixels(pix, 0, w, 0, 0, w, h)
        val wm = w - 1
        val hm = h - 1
        val wh = w * h
        val div = radius + radius + 1
        val r = IntArray(wh)
        val g = IntArray(wh)
        val b = IntArray(wh)
        var rsum: Int
        var gsum: Int
        var bsum: Int
        var x: Int
        var y: Int
        var i: Int
        var p: Int
        var yp: Int
        var yi: Int
        var yw: Int
        val vmin = IntArray(max(w, h))
        var divsum = div + 1 shr 1
        divsum *= divsum
        val dv = IntArray(256 * divsum)
        i = 0
        while (i < 256 * divsum) {
            dv[i] = i / divsum
            i++
        }
        yi = 0
        yw = 0
        val stack = Array(div) { IntArray(3) }
        var stackpointer: Int
        var stackstart: Int
        var sir: IntArray
        var rbs: Int
        val r1 = radius + 1
        var routsum: Int
        var goutsum: Int
        var boutsum: Int
        var rinsum: Int
        var ginsum: Int
        var binsum: Int
        y = 0
        while (y < h) {
            bsum = 0; gsum = 0; rsum = 0
            boutsum = 0; goutsum = 0; routsum = 0
            binsum = 0; ginsum = 0; rinsum = 0
            i = -radius
            while (i <= radius) {
                p = pix[yi + min(wm, max(i, 0))]
                sir = stack[i + radius]
                sir[0] = p and 0xff0000 shr 16
                sir[1] = p and 0x00ff00 shr 8
                sir[2] = p and 0x0000ff
                rbs = r1 - abs(i)
                rsum += sir[0] * rbs
                gsum += sir[1] * rbs
                bsum += sir[2] * rbs
                if (i > 0) {
                    rinsum += sir[0]; ginsum += sir[1]; binsum += sir[2]
                } else {
                    routsum += sir[0]; goutsum += sir[1]; boutsum += sir[2]
                }
                i++
            }
            stackpointer = radius
            x = 0
            while (x < w) {
                r[yi] = dv[rsum]; g[yi] = dv[gsum]; b[yi] = dv[bsum]
                rsum -= routsum; gsum -= goutsum; bsum -= boutsum
                stackstart = stackpointer - radius + div
                sir = stack[stackstart % div]
                routsum -= sir[0]; goutsum -= sir[1]; boutsum -= sir[2]
                if (y == 0) vmin[x] = min(x + radius + 1, wm)
                p = pix[yw + vmin[x]]
                sir[0] = p and 0xff0000 shr 16
                sir[1] = p and 0x00ff00 shr 8
                sir[2] = p and 0x0000ff
                rinsum += sir[0]; ginsum += sir[1]; binsum += sir[2]
                rsum += rinsum; gsum += ginsum; bsum += binsum
                stackpointer = (stackpointer + 1) % div
                sir = stack[stackpointer % div]
                routsum += sir[0]; goutsum += sir[1]; boutsum += sir[2]
                rinsum -= sir[0]; ginsum -= sir[1]; binsum -= sir[2]
                yi++
                x++
            }
            yw += w
            y++
        }
        x = 0
        while (x < w) {
            bsum = 0; gsum = 0; rsum = 0
            boutsum = 0; goutsum = 0; routsum = 0
            binsum = 0; ginsum = 0; rinsum = 0
            yp = -radius * w
            i = -radius
            while (i <= radius) {
                yi = max(0, yp) + x
                sir = stack[i + radius]
                sir[0] = r[yi]; sir[1] = g[yi]; sir[2] = b[yi]
                rbs = r1 - abs(i)
                rsum += r[yi] * rbs; gsum += g[yi] * rbs; bsum += b[yi] * rbs
                if (i > 0) {
                    rinsum += sir[0]; ginsum += sir[1]; binsum += sir[2]
                } else {
                    routsum += sir[0]; goutsum += sir[1]; boutsum += sir[2]
                }
                if (i < hm) yp += w
                i++
            }
            yi = x
            stackpointer = radius
            y = 0
            while (y < h) {
                pix[yi] = -0x1000000 and pix[yi] or (dv[rsum] shl 16) or (dv[gsum] shl 8) or dv[bsum]
                rsum -= routsum; gsum -= goutsum; bsum -= boutsum
                stackstart = stackpointer - radius + div
                sir = stack[stackstart % div]
                routsum -= sir[0]; goutsum -= sir[1]; boutsum -= sir[2]
                if (x == 0) vmin[y] = min(y + r1, hm) * w
                p = x + vmin[y]
                sir[0] = r[p]; sir[1] = g[p]; sir[2] = b[p]
                rinsum += sir[0]; ginsum += sir[1]; binsum += sir[2]
                rsum += rinsum; gsum += ginsum; bsum += binsum
                stackpointer = (stackpointer + 1) % div
                sir = stack[stackpointer]
                routsum += sir[0]; goutsum += sir[1]; boutsum += sir[2]
                rinsum -= sir[0]; ginsum -= sir[1]; binsum -= sir[2]
                yi += w
                y++
            }
            x++
        }
        bitmap.setPixels(pix, 0, w, 0, 0, w, h)
        return bitmap
    }
    fun triggerWidgetUpdate(ctx: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                ScheduleWidget().updateAll(ctx)
            } catch (_: Exception) {
            }
        }
    }
    fun scheduleNextExactUpdate(ctx: Context) {
        try {
            val now = LocalDateTime.now()
            val lessonsArr = loadLessonsJson(ctx)
            if (lessonsArr.length() == 0) return
            var nextTrigger: LocalDateTime? = null
            for (offset in 0..7) {
                val targetDate = now.toLocalDate().plusDays(offset.toLong())
                val dow = targetDate.dayOfWeek.value
                for (i in 0 until lessonsArr.length()) {
                    val o = lessonsArr.getJSONObject(i)
                    if (o.getInt("day") != dow) continue
                    val startDt = targetDate.atTime(o.getInt("startMin") / 60, o.getInt("startMin") % 60)
                    val endDt = targetDate.atTime(o.getInt("endMin") / 60, o.getInt("endMin") % 60)
                    if (startDt.isAfter(now) && (nextTrigger == null || startDt.isBefore(nextTrigger))) {
                        nextTrigger = startDt
                    }
                    if (endDt.isAfter(now) && (nextTrigger == null || endDt.isBefore(nextTrigger))) {
                        nextTrigger = endDt
                    }
                }
                if (nextTrigger != null) break
            }
            val triggerAt = nextTrigger ?: return
            val triggerMillis = triggerAt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() + 500L
            val alarmMgr = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(ctx, ScheduleWidgetReceiver::class.java).apply {
                action = "com.example.mywidgetapp.ACTION_EXACT_TICK"
            }
            val pi = PendingIntent.getBroadcast(
                ctx,
                1001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmMgr.canScheduleExactAlarms()) {
                alarmMgr.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            } else {
                alarmMgr.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            }
        } catch (_: Exception) {
        }
    }
}
class WidgetStateData(
    val isEmpty: Boolean,
    val header: String = "",
    val badge: String? = null,
    val title: String = "",
    val isTraining: Boolean = false,
    val timeText: String = "",
    val placeText: String = "",
    val countdownText: String = "",
    val dayName: String = "",
    val nextText: String = "",
    val progress: Float = 0f,
    val splitPill: String = "",
    val splitCountdown: String = "",
    val splitProgress: Float = 0f,
    val splitHomeText: String = "",
    val splitUpcoming: JSONArray = JSONArray()
)
fun computeWidgetData(now: LocalDateTime, lessonsArr: JSONArray, testsArr: JSONArray, cfg: WidgetConfig): WidgetStateData {
    if (lessonsArr.length() == 0) return WidgetStateData(isEmpty = true)
    val lang = cfg.lang
    val lessons = Array(lessonsArr.length()) { i ->
        val o = lessonsArr.getJSONObject(i)
        LessonItem(
            id = o.getString("id"),
            day = o.getInt("day"),
            startMin = o.getInt("startMin"),
            endMin = o.getInt("endMin"),
            title = o.getString("title"),
            place = o.optString("place", ""),
            isTraining = o.optBoolean("isTraining", false)
        )
    }
    val tests = Array(testsArr.length()) { i ->
        val o = testsArr.getJSONObject(i)
        TestItem(
            id = o.getString("id"),
            dateStr = o.getString("dateStr"),
            subject = o.getString("subject"),
            type = o.getString("type")
        )
    }
    val dayNames = when (lang) {
        "en" -> arrayOf("", "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY")
        "fr" -> arrayOf("", "LUNDI", "MARDI", "MERCREDI", "JEUDI", "VENDREDI", "SAMEDI", "DIMANCHE")
        "de" -> arrayOf("", "MONTAG", "DIENSTAG", "MITTWOCH", "DONNERSTAG", "FREITAG", "SAMSTAG", "SONNTAG")
        "es" -> arrayOf("", "LUNES", "MARTES", "MIÉRCOLES", "JUEVES", "VIERNES", "SÁBADO", "DOMINGO")
        else -> arrayOf("", "ПОНЕДЕЛЬНИК", "ВТОРНИК", "СРЕДА", "ЧЕТВЕРГ", "ПЯТНИЦА", "СУББОТА", "ВОСКРЕСЕНЬЕ")
    }
    val fmtDate = DateTimeFormatter.ofPattern("dd.MM")
    for (offset in 0..7) {
        val targetDate = now.toLocalDate().plusDays(offset.toLong())
        val dow = targetDate.dayOfWeek.value
        val dayItems = lessons.filter { it.day == dow }.sortedBy { it.startMin }
        if (dayItems.isEmpty()) continue
        val dStr = targetDate.format(fmtDate)
        val totalLessons = dayItems.count { !it.isTraining }
        val homeMin = dayItems.last().endMin
        for (i in dayItems.indices) {
            val item = dayItems[i]
            val startDt = targetDate.atTime(item.startMin / 60, item.startMin % 60)
            val endDt = targetDate.atTime(item.endMin / 60, item.endMin % 60)
            val isCurrent = !now.isBefore(startDt) && now.isBefore(endDt)
            val isUpcoming = now.isBefore(startDt)
            if (isCurrent || isUpcoming) {
                val lessonsBeforeOrAt = dayItems.take(i + 1).count { !it.isTraining }
                val rem = if (item.isTraining) 0 else if (isCurrent) (totalLessons - lessonsBeforeOrAt) else (totalLessons - lessonsBeforeOrAt + 1)
                val header = if (item.isTraining) {
                    when (lang) {
                        "en" -> if (isCurrent) "TRAINING NOW" else "NEXT TRAINING"
                        "fr" -> if (isCurrent) "ENTRAÎNEMENT" else "PROCHAIN ENTRAÎNEMENT"
                        "de" -> if (isCurrent) "JETZT TRAINING" else "NÄCHSTES TRAINING"
                        "es" -> if (isCurrent) "ENTRENANDO" else "PRÓXIMO ENTRENO"
                        else -> if (isCurrent) "СЕЙЧАС ТРЕНИРОВКА" else "СЛЕДУЮЩАЯ ТРЕНИРОВКА"
                    }
                } else {
                    when (lang) {
                        "en" -> {
                            val base = if (isCurrent) "NOW" else "UP NEXT"
                            if (!cfg.showRemaining) base
                            else if (isCurrent) "$base • $rem LEFT"
                            else if (i == 0) "$base • $totalLessons CLASSES"
                            else "$base • $rem LEFT"
                        }
                        "fr" -> {
                            val base = if (isCurrent) "MAINTENANT" else "SUIVANT"
                            if (!cfg.showRemaining) base
                            else if (isCurrent) "$base • RESTE $rem"
                            else if (i == 0) "$base • TOTAL $totalLessons"
                            else "$base • RESTE $rem"
                        }
                        "de" -> {
                            val base = if (isCurrent) "JETZT" else "NÄCHSTE"
                            if (!cfg.showRemaining) base
                            else if (isCurrent) "$base • NOCH $rem"
                            else if (i == 0) "$base • GESAMT $totalLessons"
                            else "$base • NOCH $rem"
                        }
                        "es" -> {
                            val base = if (isCurrent) "AHORA" else "SIGUIENTE"
                            if (!cfg.showRemaining) base
                            else if (isCurrent) "$base • QUEDAN $rem"
                            else if (i == 0) "$base • TOTAL $totalLessons"
                            else "$base • QUEDAN $rem"
                        }
                        else -> {
                            val base = if (isCurrent) "СЕЙЧАС" else "СЛЕДУЮЩИЙ"
                            if (!cfg.showRemaining) base
                            else if (isCurrent) "$base • ОСТАЛОСЬ $rem"
                            else if (i == 0) "$base • ВСЕГО $totalLessons УР."
                            else "$base • ОСТАЛОСЬ $rem УР."
                        }
                    }
                }
                val testMatch = if (item.isTraining) null else tests.find {
                    it.dateStr.trim() == dStr && subjectsMatch(item.title, it.subject)
                }?.type
                val diffMins = if (isCurrent) {
                    Duration.between(now, endDt).toMinutes() + 1
                } else {
                    Duration.between(now, startDt).toMinutes() + 1
                }.coerceAtLeast(1)
                val cdStr = when (lang) {
                    "en" -> (if (isCurrent) "Ends in: " else "Starts in: ") + formatMinutesHuman(diffMins, lang)
                    "fr" -> (if (isCurrent) "Fin dans : " else "Début dans : ") + formatMinutesHuman(diffMins, lang)
                    "de" -> (if (isCurrent) "Endet in: " else "Beginnt in: ") + formatMinutesHuman(diffMins, lang)
                    "es" -> (if (isCurrent) "Termina en: " else "Empieza en: ") + formatMinutesHuman(diffMins, lang)
                    else -> (if (isCurrent) "До конца: " else "До начала: ") + formatMinutesHuman(diffMins, lang)
                }
                val nxt = dayItems.getOrNull(i + 1)
                val nextStr = if (!cfg.showNext) "" else if (nxt != null) {
                    val nextWord = when (lang) {
                        "en" -> "Next"
                        "fr" -> "Ensuite"
                        "de" -> "Danach"
                        "es" -> "Luego"
                        else -> "Далее"
                    }
                    val trWord = when (lang) {
                        "en" -> "Training"
                        "fr" -> "Entraînement"
                        "de" -> "Training"
                        "es" -> "Entreno"
                        else -> "Тренировка"
                    }
                    if (nxt.isTraining) "$nextWord: $trWord (${fmtMin(nxt.startMin)})"
                    else "$nextWord: ${nxt.title}" + if (nxt.place.isNotBlank()) " • ${nxt.place}" else ""
                } else {
                    when (lang) {
                        "en" -> if (item.isTraining) "End of day" else "Last class"
                        "fr" -> if (item.isTraining) "Fin de journée" else "Dernier cours"
                        "de" -> if (item.isTraining) "Tagesende" else "Letzte Stunde"
                        "es" -> if (item.isTraining) "Fin del día" else "Última clase"
                        else -> if (item.isTraining) "Конец дня" else "Последний урок"
                    }
                }
                val activeProgress = if (isCurrent) {
                    val total = (item.endMin - item.startMin).coerceAtLeast(1).toFloat()
                    val passed = Duration.between(startDt, now).toMinutes().toFloat()
                    (passed / total).coerceIn(0.05f, 1f)
                } else if (offset == 0 && i > 0) {
                    val prevEndDt = targetDate.atTime(dayItems[i - 1].endMin / 60, dayItems[i - 1].endMin % 60)
                    val totalBreak = Duration.between(prevEndDt, startDt).toMinutes().coerceAtLeast(1).toFloat()
                    val passedBreak = Duration.between(prevEndDt, now).toMinutes().toFloat()
                    (passedBreak / totalBreak).coerceIn(0.05f, 1f)
                } else {
                    0.05f
                }
                val roomWord = when (lang) {
                    "en" -> "room"
                    "fr" -> "salle"
                    "de" -> "Raum"
                    "es" -> "aula"
                    else -> "каб."
                }
                val placeFormatted = if (!cfg.showPlace || item.place.isBlank()) ""
                else if (item.isTraining) item.place
                else "$roomWord ${item.place}"
                val splitPill = when {
                    item.isTraining -> when (lang) {
                        "en" -> if (isCurrent) "TRAINING" else "SOON"
                        "fr" -> if (isCurrent) "SPORT" else "BIENTÔT"
                        "de" -> if (isCurrent) "TRAINING" else "BALD"
                        "es" -> if (isCurrent) "ENTRENO" else "PRONTO"
                        else -> if (isCurrent) "ТРЕНИРОВКА" else "СКОРО"
                    }
                    isCurrent -> when (lang) {
                        "en" -> "IN CLASS"
                        "fr" -> "EN COURS"
                        "de" -> "UNTERRICHT"
                        "es" -> "EN CLASE"
                        else -> "ИДЁТ УРОК"
                    }
                    offset == 0 && i > 0 -> when (lang) {
                        "en" -> "BREAK"
                        "fr" -> "PAUSE"
                        "de" -> "PAUSE"
                        "es" -> "DESCANSO"
                        else -> "ПЕРЕМЕНА"
                    }
                    else -> dayNames[dow]
                }
                val splitCd = when (lang) {
                    "en" -> if (isCurrent) "${formatMinutesHuman(diffMins, lang)} left" else "in ${formatMinutesHuman(diffMins, lang)}"
                    "fr" -> if (isCurrent) "reste ${formatMinutesHuman(diffMins, lang)}" else "dans ${formatMinutesHuman(diffMins, lang)}"
                    "de" -> if (isCurrent) "noch ${formatMinutesHuman(diffMins, lang)}" else "in ${formatMinutesHuman(diffMins, lang)}"
                    "es" -> if (isCurrent) "quedan ${formatMinutesHuman(diffMins, lang)}" else "en ${formatMinutesHuman(diffMins, lang)}"
                    else -> if (isCurrent) "осталось ${formatMinutesHuman(diffMins, lang).removeSuffix(".")}" else "через ${formatMinutesHuman(diffMins, lang).removeSuffix(".")}"
                }
                val upcomingJson = JSONArray()
                for (j in (i + 1) until dayItems.size) {
                    val u = dayItems[j]
                    val lessonNum = dayItems.take(j + 1).count { !it.isTraining }
                    val hasUpcomingTest = !u.isTraining && tests.any {
                        it.dateStr.trim() == dStr && subjectsMatch(u.title, it.subject)
                    }
                    val mark = if (hasUpcomingTest) " !" else ""
                    val label = if (u.isTraining) "• ${u.title}" else "$lessonNum. ${u.title}$mark"
                    upcomingJson.put(label)
                }
                val homePrefix = when (lang) {
                    "en" -> "Home: "
                    "fr" -> "Maison : "
                    "de" -> "Zuhause: "
                    "es" -> "Casa: "
                    else -> "Домой: "
                }
                return WidgetStateData(
                    isEmpty = false,
                    header = header,
                    badge = testMatch,
                    title = item.title,
                    isTraining = item.isTraining,
                    timeText = "${fmtMin(item.startMin)} – ${fmtMin(item.endMin)}",
                    placeText = placeFormatted,
                    countdownText = cdStr,
                    dayName = dayNames[dow],
                    nextText = nextStr,
                    progress = activeProgress,
                    splitPill = splitPill,
                    splitCountdown = splitCd,
                    splitProgress = activeProgress,
                    splitHomeText = "$homePrefix${fmtMin(homeMin)}",
                    splitUpcoming = upcomingJson
                )
            }
        }
    }
    return WidgetStateData(isEmpty = true)
}
fun fmtMin(m: Int): String = "%02d:%02d".format(m / 60, m % 60)
fun formatMinutesHuman(g: Long, lang: String = "ru"): String {
    return when (lang) {
        "en" -> if (g < 60) "$g min" else if (g < 1440) {
            val h = g / 60; val m = g % 60; if (m > 0) "$h h $m min" else "$h h"
        } else "${g / 1440} d ${(g % 1440) / 60} h"
        "fr" -> if (g < 60) "$g min" else if (g < 1440) {
            val h = g / 60; val m = g % 60; if (m > 0) "$h h $m min" else "$h h"
        } else "${g / 1440} j ${(g % 1440) / 60} h"
        "de" -> if (g < 60) "$g Min." else if (g < 1440) {
            val h = g / 60; val m = g % 60; if (m > 0) "$h Std. $m Min." else "$h Std."
        } else "${g / 1440} T. ${(g % 1440) / 60} Std."
        "es" -> if (g < 60) "$g min" else if (g < 1440) {
            val h = g / 60; val m = g % 60; if (m > 0) "$h h $m min" else "$h h"
        } else "${g / 1440} d ${(g % 1440) / 60} h"
        else -> if (g < 60) "$g мин." else if (g < 1440) {
            val h = g / 60; val m = g % 60; if (m > 0) "$h ч $m мин." else "$h ч"
        } else "${g / 1440} д ${(g % 1440) / 60} ч"
    }
}
class ScheduleWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val lessons = ScheduleStore.loadLessonsJson(context)
        val tests = ScheduleStore.loadTestsJson(context)
        val cfg = ScheduleStore.loadConfig(context)
        val pal = resolveWidgetColors(context, cfg)
        val data = computeWidgetData(LocalDateTime.now(), lessons, tests, cfg)
        val bgBitmap = if (cfg.hasBgImage && ScheduleStore.renderedBgFile(context).exists()) {
            BitmapFactory.decodeFile(ScheduleStore.renderedBgFile(context).absolutePath)
        } else null
        ScheduleStore.scheduleNextExactUpdate(context)
        provideContent {
            WidgetView(data, cfg, pal, bgBitmap)
        }
    }
}
class ScheduleWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ScheduleWidget()
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val act = intent.action
        if (act == Intent.ACTION_USER_PRESENT ||
            act == Intent.ACTION_SCREEN_ON ||
            act == Intent.ACTION_TIME_TICK ||
            act == "com.example.mywidgetapp.ACTION_EXACT_TICK"
        ) {
            ScheduleStore.triggerWidgetUpdate(context)
            ScheduleStore.scheduleNextExactUpdate(context)
        }
    }
}
@Composable
private fun WidgetView(data: WidgetStateData, cfg: WidgetConfig, pal: ResolvedPalette, bgBitmap: Bitmap?) {
    val ctx = LocalContext.current
    val lang = cfg.lang
    val baseColor = Color(pal.bg)
    val inkColor = Color(pal.text)
    val bg = ColorProvider(day = baseColor, night = baseColor)
    val ink = ColorProvider(day = inkColor, night = inkColor)
    val sub = ColorProvider(day = inkColor.copy(alpha = 0.70f), night = inkColor.copy(alpha = 0.70f))
    val pillBg = ColorProvider(day = inkColor.copy(alpha = 0.16f), night = inkColor.copy(alpha = 0.16f))
    val alertBg = ColorProvider(day = inkColor.copy(alpha = 0.24f), night = inkColor.copy(alpha = 0.24f))
    val isMaterialYouWidget = cfg.widgetStyle == 2
    val shapeIconBitmap = if (isMaterialYouWidget) {
        buildExpressiveShapeBitmap(96, 96, inkColor.copy(alpha = 0.18f).toArgb(), cfg.shapePreset, horizontalStretch = false)
    } else null
    val badgeShapeBitmap = if (isMaterialYouWidget) {
        buildExpressiveShapeBitmap(220, 64, inkColor.copy(alpha = 0.24f).toArgb(), cfg.shapePreset, horizontalStretch = true)
    } else null
    val openApp = actionStartActivity(Intent(ctx, MainActivity::class.java))
    val rootMod = if (bgBitmap != null) {
        GlanceModifier
            .fillMaxSize()
            .cornerRadius(22.dp)
            .appWidgetBackground()
            .clickable(openApp)
    } else {
        GlanceModifier
            .fillMaxSize()
            .cornerRadius(22.dp)
            .background(bg)
            .appWidgetBackground()
            .clickable(openApp)
    }
    Box(modifier = rootMod) {
        if (bgBitmap != null) {
            Image(
                provider = ImageProvider(bgBitmap),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = GlanceModifier.fillMaxSize()
            )
        }
        if (data.isEmpty) {
            val emptyHint = when (lang) {
                "en" -> "Tap to configure schedule"
                "fr" -> "Appuyez pour configurer"
                "de" -> "Tippen zum Einrichten"
                "es" -> "Toca para configurar"
                else -> "Нажмите, чтобы настроить расписание"
            }
            Column(
                modifier = GlanceModifier.fillMaxSize().padding(16.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically,
                horizontalAlignment = Alignment.Horizontal.CenterHorizontally
            ) {
                Text(
                    text = emptyHint,
                    style = TextStyle(color = ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                )
            }
        } else if (cfg.widgetStyle == 1) {
            Row(
                modifier = GlanceModifier.fillMaxSize().padding(14.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Column(modifier = GlanceModifier.defaultWeight().fillMaxHeight()) {
                    Row(verticalAlignment = Alignment.Vertical.CenterVertically) {
                        Box(
                            modifier = GlanceModifier
                                .cornerRadius(8.dp)
                                .background(pillBg)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = data.splitPill,
                                style = TextStyle(color = ink, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                        }
                        if (!data.badge.isNullOrBlank()) {
                            Spacer(GlanceModifier.width(6.dp))
                            Box(
                                modifier = GlanceModifier
                                    .cornerRadius(8.dp)
                                    .background(alertBg)
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = data.badge.uppercase(),
                                    style = TextStyle(color = ink, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    maxLines = 1
                                )
                            }
                        } else if (data.placeText.isNotBlank()) {
                            Spacer(GlanceModifier.width(8.dp))
                            Text(
                                text = data.placeText,
                                style = TextStyle(color = ink, fontSize = 12.sp, fontWeight = FontWeight.Medium),
                                maxLines = 1
                            )
                        }
                    }
                    Spacer(GlanceModifier.height(6.dp))
                    Text(
                        text = data.title.uppercase(),
                        style = TextStyle(color = ink, fontSize = 19.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                    Spacer(GlanceModifier.height(2.dp))
                    Text(
                        text = if (!data.badge.isNullOrBlank() && data.placeText.isNotBlank()) "${data.timeText} • ${data.placeText}" else data.timeText,
                        style = TextStyle(color = ink, fontSize = 13.sp, fontWeight = FontWeight.Medium),
                        maxLines = 1
                    )
                    Spacer(GlanceModifier.height(2.dp))
                    Text(
                        text = data.splitCountdown,
                        style = TextStyle(color = ink, fontSize = 12.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                    if (cfg.showProgress) {
                        Spacer(GlanceModifier.height(5.dp))
                        val progBmp = buildProgressBitmap(
                            progress = data.splitProgress,
                            activeColor = inkColor.toArgb(),
                            trackColor = inkColor.copy(alpha = 0.25f).toArgb(),
                            wavy = false,
                            widthPx = 420,
                            heightPx = 18
                        )
                        Image(
                            provider = ImageProvider(progBmp),
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            modifier = GlanceModifier.fillMaxWidth().height(7.dp)
                        )
                    }
                    Spacer(GlanceModifier.defaultWeight())
                    Box(modifier = GlanceModifier.fillMaxWidth().height(1.dp).background(sub)) {}
                    Spacer(GlanceModifier.height(5.dp))
                    Text(
                        text = data.splitHomeText,
                        style = TextStyle(color = ink, fontSize = 12.sp, fontWeight = FontWeight.Medium),
                        maxLines = 1
                    )
                }
                Spacer(GlanceModifier.width(10.dp))
                Box(modifier = GlanceModifier.width(1.5.dp).fillMaxHeight().background(ink)) {}
                Spacer(GlanceModifier.width(10.dp))
                Column(modifier = GlanceModifier.width(112.dp).fillMaxHeight()) {
                    val upNextTitle = when (lang) {
                        "en" -> "Up next:"
                        "fr" -> "À suivre :"
                        "de" -> "Danach:"
                        "es" -> "Siguiente:"
                        else -> "Следующие:"
                    }
                    val noMoreText = when (lang) {
                        "en" -> "No more classes"
                        "fr" -> "Plus de cours"
                        "de" -> "Keine Stunden mehr"
                        "es" -> "No hay más clases"
                        else -> "Уроков больше нет"
                    }
                    Text(
                        text = upNextTitle,
                        style = TextStyle(color = ink, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                    Spacer(GlanceModifier.height(5.dp))
                    if (data.splitUpcoming.length() == 0) {
                        Text(
                            text = noMoreText,
                            style = TextStyle(color = sub, fontSize = 11.sp),
                            maxLines = 2
                        )
                    } else {
                        val shownCount = min(4, data.splitUpcoming.length())
                        for (k in 0 until shownCount) {
                            Text(
                                text = data.splitUpcoming.getString(k),
                                style = TextStyle(color = ink, fontSize = 12.sp, fontWeight = FontWeight.Medium),
                                maxLines = 1
                            )
                            Spacer(GlanceModifier.height(3.dp))
                        }
                    }
                }
            }
        } else {
            Column(modifier = GlanceModifier.fillMaxSize().padding(14.dp)) {
                Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Vertical.CenterVertically) {
                    Text(
                        text = data.header,
                        style = TextStyle(color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        modifier = GlanceModifier.defaultWeight()
                    )
                    if (!data.badge.isNullOrBlank()) {
                        if (badgeShapeBitmap != null) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = GlanceModifier
                                    .background(ImageProvider(badgeShapeBitmap))
                                    .padding(horizontal = 9.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = data.badge.uppercase(),
                                    style = TextStyle(color = ink, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    maxLines = 1
                                )
                            }
                        } else {
                            Box(
                                modifier = GlanceModifier
                                    .cornerRadius(8.dp)
                                    .background(alertBg)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = data.badge.uppercase(),
                                    style = TextStyle(color = ink, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                Spacer(GlanceModifier.height(4.dp))
                Row(verticalAlignment = Alignment.Vertical.CenterVertically) {
                    if (shapeIconBitmap != null) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = GlanceModifier
                                .size(34.dp)
                                .background(ImageProvider(shapeIconBitmap))
                        ) {
                            Text(
                                text = if (data.isTraining) "⚡" else data.title.take(1).uppercase(),
                                style = TextStyle(color = ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            )
                        }
                        Spacer(GlanceModifier.width(9.dp))
                    }
                    Text(
                        text = data.title,
                        style = TextStyle(color = ink, fontSize = 21.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                }
                Spacer(GlanceModifier.height(3.dp))
                Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Vertical.CenterVertically) {
                    Text(
                        text = data.timeText,
                        style = TextStyle(color = ink, fontSize = 15.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        modifier = GlanceModifier.defaultWeight()
                    )
                    if (data.placeText.isNotBlank()) {
                        Text(
                            text = data.placeText,
                            style = TextStyle(color = sub, fontSize = 12.sp, fontWeight = FontWeight.Medium),
                            maxLines = 1
                        )
                    }
                }
                Spacer(GlanceModifier.height(2.dp))
                Text(
                    text = data.countdownText,
                    style = TextStyle(color = sub, fontSize = 12.sp),
                    maxLines = 1
                )
                Spacer(GlanceModifier.defaultWeight())
                Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Vertical.CenterVertically) {
                    Text(
                        text = data.dayName,
                        style = TextStyle(color = ink, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                    Spacer(GlanceModifier.defaultWeight())
                    if (data.nextText.isNotBlank()) {
                        Text(
                            text = data.nextText,
                            style = TextStyle(color = sub, fontSize = 11.sp),
                            maxLines = 1
                        )
                    }
                }
                if (cfg.showProgress) {
                    Spacer(GlanceModifier.height(4.dp))
                    val progBmp = buildProgressBitmap(
                        progress = data.progress,
                        activeColor = inkColor.toArgb(),
                        trackColor = inkColor.copy(alpha = 0.25f).toArgb(),
                        wavy = isMaterialYouWidget,
                        widthPx = 560,
                        heightPx = if (isMaterialYouWidget) 24 else 16
                    )
                    Image(
                        provider = ImageProvider(progBmp),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = GlanceModifier.fillMaxWidth().height(if (isMaterialYouWidget) 10.dp else 6.dp)
                    )
                }
            }
        }
    }
}
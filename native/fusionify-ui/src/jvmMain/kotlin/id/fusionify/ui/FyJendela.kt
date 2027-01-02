package id.fusionify.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.ComposeWindow
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowDecoration
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import java.awt.BasicStroke
import java.awt.Dimension
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.GraphicsConfiguration
import java.awt.GraphicsDevice
import java.awt.GraphicsEnvironment
import java.awt.MouseInfo
import java.awt.Point
import java.awt.Rectangle
import java.awt.RenderingHints
import java.awt.Toolkit
import java.io.File
import java.util.Properties
import javax.swing.JPanel
import javax.swing.JWindow

// Jendela untuk Windows dan Linux.

/** Cara jendela menempel di layar. */
enum class FyTempel { Bebas, Penuh, Kiri, Kanan }

/** Area layar yang boleh dipakai jendela (tanpa taskbar atau panel). */
private fun areaKerja(g: GraphicsConfiguration): Rectangle {
    val b = g.bounds; val i = Toolkit.getDefaultToolkit().getScreenInsets(g)
    return Rectangle(b.x + i.left, b.y + i.top, b.width - i.left - i.right, b.height - i.top - i.bottom)
}

internal fun tempatTempel(area: Rectangle, t: FyTempel): Rectangle? = when (t) {
    FyTempel.Bebas -> null
    FyTempel.Penuh -> Rectangle(area)
    FyTempel.Kiri -> Rectangle(area.x, area.y, area.width / 2, area.height)
    FyTempel.Kanan -> Rectangle(area.x + area.width / 2, area.y, area.width - area.width / 2, area.height)
}

/** [b] dikecilkan dan digeser seperlunya supaya seluruhnya ada di dalam [area]. */
internal fun muatkan(area: Rectangle, b: Rectangle): Rectangle {
    val l = minOf(b.width, area.width); val t = minOf(b.height, area.height)
    return Rectangle(b.x.coerceIn(area.x, area.x + area.width - l), b.y.coerceIn(area.y, area.y + area.height - t), l, t)
}

/** Tujuan tempel saat kursor menyentuh tepi [layar] sambil menyeret jendela. */
internal fun zonaTempel(layar: Rectangle, m: Point): FyTempel? = when {
    m.x <= layar.x + 4 -> FyTempel.Kiri
    m.x >= layar.x + layar.width - 5 -> FyTempel.Kanan
    m.y <= layar.y + 3 -> FyTempel.Penuh
    else -> null
}

/** Ukuran, posisi, dan cara menempel jendela. Kalau diberi id, semuanya diingat sampai aplikasi dibuka lagi. */
@Stable
class FyKeadaanJendela internal constructor(val dasar: WindowState, private val berkas: File?) {
    internal var jendela: ComposeWindow? = null
    private var bebas: Rectangle? = null
    private var bayangan: Bayangan? = null
    var tempel by mutableStateOf(FyTempel.Bebas); private set

    init {
        // Dipulihkan sebelum jendelanya tampil, supaya tidak meloncat. Diabaikan kalau layarnya sudah tidak ada (mis. monitor kedua dicabut).
        // Di laptop kecil ukuran bawaannya bisa melebihi layar, jadi selalu dimuatkan dulu ke area kerja.
        if (!GraphicsEnvironment.isHeadless()) {
            val lingkungan = GraphicsEnvironment.getLocalGraphicsEnvironment(); val ingat = muat(berkas)
            val layar = ingat?.let { (b) -> lingkungan.screenDevices.map { it.defaultConfiguration }.firstOrNull { val i = it.bounds.intersection(b); i.width >= 120 && i.height >= 60 } }
            if (layar != null) { val a = areaKerja(layar); bebas = muatkan(a, ingat.first); tempel = ingat.second; taruh(tempatTempel(a, tempel) ?: bebas!!) }
            else if (dasar.size.isSpecified) { val a = areaKerja(lingkungan.defaultScreenDevice.defaultConfiguration); val l = dasar.size.width.value.toInt(); val t = dasar.size.height.value.toInt(); taruh(muatkan(a, Rectangle(a.x + (a.width - l) / 2, a.y + (a.height - t) / 2, l, t))) }
        }
    }

    private fun taruh(b: Rectangle) { dasar.size = DpSize(b.width.dp, b.height.dp); dasar.position = WindowPosition(b.x.dp, b.y.dp) }

    /** Tempelkan jendela, atau kembalikan ke ukuran semula dengan [FyTempel.Bebas]. */
    fun tempelkan(t: FyTempel) { val j = jendela ?: return; tempelkan(t, j.graphicsConfiguration) }

    /** [asal] = tempat jendela sebelum diseret, supaya saat dipulihkan kembali ke sana dan bukan ke tepi layar. */
    internal fun tempelkan(t: FyTempel, layar: GraphicsConfiguration, asal: Rectangle? = null) {
        val j = jendela ?: return
        if (tempel == FyTempel.Bebas && t != FyTempel.Bebas) bebas = asal ?: j.bounds
        val b = tempatTempel(areaKerja(layar), t) ?: bebas ?: return
        tempel = t; j.bounds = b
    }

    /** Lepas dari tempelan sambil diseret: ukurannya kembali, kursor tetap di posisi yang sebanding di bilah judul. */
    internal fun lepasDiBawah(m: Point) {
        val j = jendela ?: return; val b = bebas ?: return
        val bagian = (m.x - j.x).toDouble() / j.width.coerceAtLeast(1)
        tempel = FyTempel.Bebas; j.bounds = Rectangle((m.x - b.width * bagian).toInt(), j.y, b.width, b.height)
    }

    /** Setelah diseret bebas, bilah judul tidak boleh tertinggal di luar layar. */
    internal fun rapikan() { val j = jendela ?: return; val a = areaKerja(j.graphicsConfiguration); val y = j.y.coerceIn(a.y, (a.y + a.height - 48).coerceAtLeast(a.y)); if (y != j.y) j.setLocation(j.x, y) }
    internal val asalSeret get() = if (tempel == FyTempel.Bebas) jendela?.bounds else bebas

    fun kecilkan() { dasar.isMinimized = true }

    internal fun pratinjau(zona: FyTempel?, layar: GraphicsConfiguration?, warna: Color) {
        if (zona == null || layar == null) { bayangan?.sembunyi(); return }
        if (!layar.device.isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT)) return
        (bayangan ?: Bayangan().also { bayangan = it }).tampil(tempatTempel(areaKerja(layar), zona)!!, java.awt.Color(warna.toArgb()))
    }

    internal fun pasang(j: ComposeWindow) {
        jendela = j; j.minimumSize = Dimension(360, 480)
    }

    internal fun lepas() { bayangan?.dispose(); bayangan = null }

    internal fun simpan() {
        val f = berkas ?: return; val j = jendela ?: return
        val b = (if (tempel == FyTempel.Bebas) j.bounds else bebas) ?: return
        runCatching { f.parentFile.mkdirs(); f.outputStream().use { o -> Properties().apply { put("x", "${b.x}"); put("y", "${b.y}"); put("lebar", "${b.width}"); put("tinggi", "${b.height}"); put("tempel", tempel.name) }.store(o, null) } }
    }

    internal companion object {
        fun muat(f: File?): Pair<Rectangle, FyTempel>? = runCatching {
            if (f == null || !f.exists()) return null
            val p = Properties().apply { f.inputStream().use { load(it) } }; fun n(k: String) = p.getProperty(k).toInt()
            Rectangle(n("x"), n("y"), n("lebar").coerceAtLeast(360), n("tinggi").coerceAtLeast(480)) to FyTempel.valueOf(p.getProperty("tempel"))
        }.getOrNull()
    }
}

/** Garis putus-putus di layar: tempat kosong yang akan diisi jendela kalau dilepas sekarang. */
private class Bayangan : JWindow() {
    private var warna = java.awt.Color.BLUE
    init {
        background = java.awt.Color(0, 0, 0, 0); focusableWindowState = false; isAlwaysOnTop = true
        contentPane = object : JPanel() {
            init { isOpaque = false }
            override fun paintComponent(g: Graphics) {
                val d = g as Graphics2D; d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
                val j = 12; val r = 44
                d.color = java.awt.Color(warna.red, warna.green, warna.blue, 46); d.fillRoundRect(j, j, width - 2 * j, height - 2 * j, r, r)
                d.color = warna; d.stroke = BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f, floatArrayOf(14f, 13f), 0f); d.drawRoundRect(j, j, width - 2 * j, height - 2 * j, r, r)
            }
        }
    }
    fun tampil(b: Rectangle, w: java.awt.Color) { warna = w; if (bounds != b) bounds = b; if (!isVisible) isVisible = true }
    fun sembunyi() { if (isVisible) isVisible = false }
}

internal fun folderSetelan(id: String): File = File(
    if (DI_WINDOWS) System.getenv("APPDATA") ?: System.getProperty("user.home")
    else System.getenv("XDG_CONFIG_HOME")?.takeIf { it.isNotBlank() } ?: (System.getProperty("user.home") + "/.config"), id)

/** [id] = nama paket aplikasi, mis. "id.fusionify.toko". Tanpa id, ukuran jendela tidak diingat. */
@Composable
fun rememberFyJendela(id: String? = null, ukuran: DpSize = DpSize(1120.dp, 760.dp)): FyKeadaanJendela =
    remember(id) { FyKeadaanJendela(WindowState(size = ukuran, position = WindowPosition(Alignment.Center)), id?.let { File(folderSetelan(it), "jendela.properties") }) }

private val LocalFyJendela = staticCompositionLocalOf<Pair<FyKeadaanJendela, () -> Unit>?> { null }

/**
 * Jendela aplikasi dengan bilah judul FUSIONIFY. Isinya wajib dibungkus [FyTema], lalu [FyBingkaiJendela].
 * Menutup jendela bertanya dulu kalau ada isian yang dijaga [rememberFyPenjaga] dan belum disimpan.
 * [onTombol] menerima semua tombol papan ketik lebih dulu, untuk pintasan seperti Ctrl K.
 * [bingkaiSistem] = pakai bilah judul bawaan Windows atau Linux, mis. untuk orang yang memakai pengatur jendela petak.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun FyJendela(onTutup: () -> Unit, judul: String, keadaan: FyKeadaanJendela = rememberFyJendela(), ikon: Painter? = null, bingkaiSistem: Boolean = false, onTombol: (KeyEvent) -> Boolean = { false }, content: @Composable FrameWindowScope.() -> Unit) {
    val pintu = remember { FyPintu() }; val tutup = { pintu.lewat { keadaan.simpan(); onTutup() } }
    Window(tutup, keadaan.dasar, title = judul, icon = ikon, decoration = if (bingkaiSistem) WindowDecoration.SystemDefault else WindowDecoration.Undecorated(if (keadaan.tempel == FyTempel.Penuh) 0.dp else 6.dp), onPreviewKeyEvent = onTombol) {
        DisposableEffect(window) { keadaan.pasang(window); onDispose { keadaan.lepas() } }
        CompositionLocalProvider(LocalFyPintu provides pintu, LocalFyJendela provides if (bingkaiSistem) null else keadaan to tutup) { content() }
    }
}

/**
 * Bilah judul dan garis tepi jendela. Seret ke tepi layar untuk menempelkan, klik dua kali untuk memenuhi layar, klik kanan untuk menu.
 * [tengah] biasanya [FyTombolPalet]; nilainya true kalau jendelanya sempit. Di jendela berbingkai sistem hanya isinya yang tampil.
 */
@Composable
fun FyBingkaiJendela(judul: String, logo: Painter? = null, tengah: (@Composable (sempit: Boolean) -> Unit)? = null, content: @Composable () -> Unit) {
    val (k, tutup) = LocalFyJendela.current ?: run { content(); return }
    val w = FyTema.warna; val b = FyTema.bahasa; val aktif = LocalWindowInfo.current.isWindowFocused; val penuh = k.tempel == FyTempel.Penuh
    Column(Modifier.fillMaxSize().background(w.card).drawBehind { if (!penuh) drawRect(w.edge) }.padding(if (penuh) 0.dp else TebalGaris)) {
        FyWilayahMenu({ menuJendela(k, b, tutup) }) {
            BoxWithConstraints(Modifier.fillMaxWidth().height(48.dp).background(w.card).drawBehind { val t = TebalGaris.toPx(); drawRect(w.edge, Offset(0f, size.height - t), Size(size.width, t)) }.seret(k, w.blueLight).padding(bottom = TebalGaris)) {
                val sempit = maxWidth < FyKelas.sedang
                Row(Modifier.align(Alignment.CenterStart).padding(start = 12.dp).widthIn(max = maxWidth * if (tengah == null) 0.6f else 0.32f), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
                    if (logo != null) Image(logo, null, Modifier.size(26.dp))
                    FyTeks(judul, gaya = FyTema.teks.kecil.copy(fontWeight = FyTema.teks.tebal.fontWeight), warna = if (aktif) w.ink else w.ink3, maksBaris = 1)
                }
                if (tengah != null) Box(Modifier.align(if (sempit) Alignment.CenterEnd else Alignment.Center).padding(end = if (sempit) 144.dp else 0.dp)) { tengah(sempit) }
                Row(Modifier.align(Alignment.CenterEnd).fillMaxHeight()) {
                    TombolJendela(FyGambar.JendelaKecilkan, b.kecilkan) { k.kecilkan() }
                    val lekat = k.tempel != FyTempel.Bebas
                    TombolJendela(if (lekat) FyGambar.JendelaPulihkan else FyGambar.JendelaBesarkan, if (lekat) b.pulihkan else b.besarkan) { k.tempelkan(if (lekat) FyTempel.Bebas else FyTempel.Penuh) }
                    TombolJendela(FyGambar.Tutup, b.tutup, bahaya = true, tutup)
                }
            }
        }
        Box(Modifier.fillMaxWidth().weight(1f)) { content() }
    }
}

private fun menuJendela(k: FyKeadaanJendela, b: FyBahasa, tutup: () -> Unit) = listOf(
    FyIsiMenu(b.pulihkan, FyGambar.JendelaPulihkan, aktif = k.tempel != FyTempel.Bebas) { k.tempelkan(FyTempel.Bebas) },
    FyIsiMenu(b.besarkan, FyGambar.JendelaBesarkan, aktif = k.tempel != FyTempel.Penuh) { k.tempelkan(FyTempel.Penuh) },
    FyIsiMenu(b.tempelKiri, FyGambar.Kembali, aktif = k.tempel != FyTempel.Kiri) { k.tempelkan(FyTempel.Kiri) },
    FyIsiMenu(b.tempelKanan, FyGambar.Maju, aktif = k.tempel != FyTempel.Kanan) { k.tempelkan(FyTempel.Kanan) },
    FyIsiMenu(b.kecilkan, FyGambar.JendelaKecilkan) { k.kecilkan() },
    FyIsiMenu(b.tutup, FyGambar.Tutup, pintasan = "Alt F4", bahaya = true, pisah = true, onPilih = tutup),
)

@Composable
private fun TombolJendela(ikon: FyGambar, ket: String, bahaya: Boolean = false, onClick: () -> Unit) {
    val w = FyTema.warna; val sumber = remember { MutableInteractionSource() }; val disorot by sumber.collectIsHoveredAsState()
    Box(Modifier.size(48.dp, 46.dp).clickable(sumber, null, role = Role.Button, onClick = onClick).fyFokus(sumber, 12.dp, (-4).dp).semantics { contentDescription = ket }.background(if (!disorot) Color.Transparent else if (bahaya) w.dangerFill else w.surface2), Alignment.Center) {
        FyIkon(ikon, ukuran = 20.dp, warna = if (disorot && bahaya) w.onDark else w.ink2); FyPetunjuk(ket, sumber)
    }
}

private fun kursor() = runCatching { MouseInfo.getPointerInfo() }.getOrNull()

private fun Modifier.seret(k: FyKeadaanJendela, warna: Color) = pointerInput(k, warna) {
    var ketukTadi = 0L
    awaitEachGesture {
        awaitFirstDown()
        if (!currentEvent.buttons.isPrimaryPressed) return@awaitEachGesture
        val j = k.jendela ?: return@awaitEachGesture; val m0 = kursor()?.location ?: return@awaitEachGesture
        val asal = k.asalSeret; var jarak: Point? = null; var zona: FyTempel? = null
        try {
            while (true) {
                val e = awaitPointerEvent(); val p = kursor(); val m = p?.location
                if (m != null) {
                    if (jarak == null && m0.distance(m) > 5) { if (k.tempel != FyTempel.Bebas) k.lepasDiBawah(m); jarak = Point(m.x - j.x, m.y - j.y) }
                    jarak?.let { a -> j.setLocation(m.x - a.x, m.y - a.y); val layar = p.device.defaultConfiguration; zona = zonaTempel(layar.bounds, m); k.pratinjau(zona, layar, warna) }
                }
                e.changes.forEach { it.consume() }
                if (e.changes.none { it.pressed }) break
            }
        } finally { k.pratinjau(null, null, warna) }
        val z = zona
        if (jarak != null) { ketukTadi = 0; if (z != null) k.tempelkan(z, kursor()?.device?.defaultConfiguration ?: j.graphicsConfiguration, asal) else k.rapikan() }
        else { val kini = System.currentTimeMillis(); if (kini - ketukTadi < 400) { ketukTadi = 0; k.tempelkan(if (k.tempel == FyTempel.Bebas) FyTempel.Penuh else FyTempel.Bebas) } else ketukTadi = kini }
    }
}

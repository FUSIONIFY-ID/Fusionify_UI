package id.fusionify.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay

// Bagian untuk tetikus dan papan ketik. Di layar sentuh tidak ada yang berubah.

/* ---------- Sorot ---------- */

/** Tinggi stiker: 1 = ditekan rata, -0.5 = terangkat karena disorot tetikus, 0 = diam. */
@Composable
internal fun tinggiStiker(sumber: InteractionSource, rata: Boolean, aktif: Boolean = true): State<Float> {
    val disorot by sumber.collectIsHoveredAsState()
    return animateFloatAsState(if (rata) 1f else if (disorot && aktif && !FyTema.diam) -0.5f else 0f, tween(90))
}

internal fun Modifier.tangan(aktif: Boolean = true) = if (aktif) pointerHoverIcon(PointerIcon.Hand) else this

/* ---------- Petunjuk ---------- */

private class DiAtas(private val jarak: Int, private val diBawah: Boolean) : PopupPositionProvider {
    override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
        val x = (anchorBounds.center.x - popupContentSize.width / 2).coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0))
        val atas = anchorBounds.top - jarak - popupContentSize.height; val bawah = anchorBounds.bottom + jarak
        val muatBawah = bawah + popupContentSize.height <= windowSize.height
        return IntOffset(x, if (diBawah && muatBawah || atas < 0) bawah else atas)
    }
}

/**
 * Tulisan kecil yang muncul saat tombol ikon disorot tetikus atau kena fokus papan ketik. [FyTombolIkon] sudah memakainya sendiri.
 * Isinya hanya pelengkap: tombolnya tetap wajib punya keterangan untuk pembaca layar.
 */
@Composable
internal fun FyPetunjuk(teks: String, sumber: InteractionSource, diBawah: Boolean = true) {
    val disorot by sumber.collectIsHoveredAsState(); val fokus by sumber.collectIsFocusedAsState()
    var tampil by remember { mutableStateOf(false) }
    var ditekan by remember { mutableStateOf(false) } // sudah dipakai: jangan muncul lagi sampai ditinggalkan
    LaunchedEffect(sumber) { sumber.interactions.collect { if (it is PressInteraction.Press) ditekan = true } }
    LaunchedEffect(disorot, fokus, ditekan) { if (!disorot && !fokus) { tampil = false; ditekan = false } else if (ditekan) tampil = false else { delay(550); tampil = true } }
    if (!tampil) return
    val w = FyTema.warna
    val posisi = with(androidx.compose.ui.platform.LocalDensity.current) { DiAtas(8.dp.roundToPx(), diBawah) }
    Popup(posisi, properties = PopupProperties(focusable = false)) {
        FyTeks(teks, Modifier.semantics { hideFromAccessibility() }.background(w.inverseBg, RoundedCornerShape(FySudut.s)).widthIn(max = 280.dp).padding(horizontal = 11.dp, vertical = 6.dp), FyTema.teks.kecil, w.inverseFg)
    }
}

/* ---------- Bilah gulir ---------- */

/** Bilah gulir kapsul biru untuk tetikus. Di Android tidak menggambar apa pun karena di sana orang menggulir dengan jari. */
@Composable expect fun BoxScope.FyBilahGulir(keadaan: ScrollState)
@Composable expect fun BoxScope.FyBilahGulir(keadaan: LazyListState)
@Composable expect fun BoxScope.FyBilahGulir(keadaan: LazyGridState)

/* ---------- Menu ---------- */

/** Satu baris menu. [pintasan] hanya ditampilkan, penekanannya ditangani aplikasi. [pisah] = garis pemisah di atasnya. */
@Immutable
data class FyIsiMenu(val label: String, val ikon: FyGambar? = null, val pintasan: String? = null, val bahaya: Boolean = false, val aktif: Boolean = true, val pisah: Boolean = false, val onPilih: () -> Unit)

private class DiTitik(private val titik: IntOffset) : PopupPositionProvider {
    override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
        val x = anchorBounds.left + titik.x; val y = anchorBounds.top + titik.y
        return IntOffset(if (x + popupContentSize.width > windowSize.width) (x - popupContentSize.width).coerceAtLeast(0) else x, if (y + popupContentSize.height > windowSize.height) (y - popupContentSize.height).coerceAtLeast(0) else y)
    }
}

/** Menu stiker yang muncul di [titik] (piksel, dihitung dari sudut kiri atas wadahnya). Panah memilih, Enter menjalankan, Esc menutup. */
@Composable
fun FyMenu(terbuka: Boolean, onTutup: () -> Unit, isi: List<FyIsiMenu>, titik: IntOffset = IntOffset.Zero) {
    if (!terbuka || isi.isEmpty()) return
    val w = FyTema.warna; val fokus = remember { FocusRequester() }
    val aktif = isi.indices.filter { isi[it].aktif }
    var kini by remember { mutableIntStateOf(-1) }
    fun geser(arah: Int) { if (aktif.isNotEmpty()) { val p = aktif.indexOf(kini); kini = aktif[if (p < 0) (if (arah > 0) 0 else aktif.lastIndex) else (p + arah + aktif.size) % aktif.size] } }
    fun pilih(i: Int) { onTutup(); isi[i].onPilih() }
    Popup(remember(titik) { DiTitik(titik) }, onTutup, PopupProperties(focusable = true)) {
        LaunchedEffect(Unit) { runCatching { fokus.requestFocus() } }
        CompositionLocalProvider(LocalFyWarnaIsi provides w.ink) {
            Column(Modifier.padding(4.dp).width(IntrinsicSize.Max).widthIn(min = 210.dp, max = 340.dp).fyStiker(w.card, FySudut.m, 5.dp).padding(6.dp).verticalScroll(rememberScrollState(), flingBehavior = fyLuncur())
                .onPreviewKeyEvent { e ->
                    if (e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (e.key) {
                        Key.DirectionDown -> geser(1); Key.DirectionUp -> geser(-1); Key.Tab -> geser(if (e.isShiftPressed) -1 else 1); Key.Escape -> onTutup()
                        Key.Enter, Key.NumPadEnter, Key.Spacebar -> if (kini in aktif) pilih(kini)
                        else -> return@onPreviewKeyEvent false
                    }
                    true
                }.focusRequester(fokus).focusTarget()) {
                isi.forEachIndexed { i, m ->
                    if (m.pisah && i > 0) Box(Modifier.padding(vertical = 5.dp, horizontal = 8.dp).fillMaxWidth().height(1.dp).background(w.line))
                    val sumber = remember { MutableInteractionSource() }; val disorot by sumber.collectIsHoveredAsState()
                    LaunchedEffect(disorot) { if (disorot && m.aktif) kini = i }
                    BarisPilih(m.label, m.ikon, m.pintasan, i == kini, if (m.bahaya) w.danger else w.ink, Modifier.alpha(if (m.aktif) 1f else 0.45f).clickable(sumber, null, m.aktif, role = Role.Button) { pilih(i) }.tangan(m.aktif))
                }
            }
        }
    }
}

@Composable
private fun BarisPilih(label: String, ikon: FyGambar?, pintasan: String?, kini: Boolean, warna: Color, modifier: Modifier) {
    val w = FyTema.warna
    Row(modifier.fillMaxWidth().background(if (kini) w.surface2 else Color.Transparent, RoundedCornerShape(FySudut.s)).defaultMinSize(minHeight = 44.dp).padding(horizontal = 11.dp), Arrangement.spacedBy(11.dp), Alignment.CenterVertically) {
        if (ikon != null) FyIkon(ikon, ukuran = 21.dp, warna = warna)
        FyTeks(label, Modifier.weight(1f).padding(end = 12.dp), FyTema.teks.kecil, warna, maksBaris = 1)
        if (pintasan != null) FyTombolKeyboard(pintasan)
    }
}

/** Nama tombol papan ketik, mis. "Ctrl K". */
@Composable
fun FyTombolKeyboard(teks: String, modifier: Modifier = Modifier) {
    val w = FyTema.warna
    FyTeks(teks, modifier.background(w.line, RoundedCornerShape(7.dp)).padding(bottom = 2.dp).background(w.surface, RoundedCornerShape(7.dp)).padding(horizontal = 7.dp, vertical = 2.dp), FyTema.teks.label, w.ink2, maksBaris = 1)
}

/**
 * Membuka [FyMenu] saat isinya diklik kanan, atau saat tombol Menu / Shift F10 ditekan di dalamnya.
 * Semua aksinya wajib punya jalan lain yang kelihatan (tombol), karena klik kanan tidak ada di layar sentuh.
 */
@Composable
fun FyWilayahMenu(isi: () -> List<FyIsiMenu>, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    var titik by remember { mutableStateOf<IntOffset?>(null) }; var ukuran by remember { mutableStateOf(IntSize.Zero) }
    Box(modifier.onGloballyPositioned { ukuran = it.size }
        .onPreviewKeyEvent { e -> if (e.type == KeyEventType.KeyDown && (e.key == Key.Menu && titik == null || e.key == Key.F10 && e.isShiftPressed)) { titik = IntOffset(ukuran.width / 4, ukuran.height / 2); true } else false }
        .pointerInput(Unit) { awaitPointerEventScope { while (true) { val e = awaitPointerEvent(PointerEventPass.Initial)
            if (e.type == PointerEventType.Press && e.buttons.isSecondaryPressed && e.changes.first().type == PointerType.Mouse) { val p = e.changes.first(); p.consume(); titik = IntOffset(p.position.x.toInt(), p.position.y.toInt()) } } } }) {
        content()
        FyMenu(titik != null, { titik = null }, if (titik != null) isi() else emptyList(), titik ?: IntOffset.Zero)
    }
}

/* ---------- Palet perintah ---------- */

/** Satu perintah di palet. [kata] = kata lain yang ikut dicari. */
@Immutable
data class FyPerintah(val label: String, val ikon: FyGambar, val kelompok: String, val pintasan: String? = null, val kata: String = "", val onPilih: () -> Unit)

/** Pembuka [FyPalet]: kapsul dengan tulisan, atau hanya ikon kalau [sempit]. */
@Composable
fun FyTombolPalet(onClick: () -> Unit, modifier: Modifier = Modifier, sempit: Boolean = false, pintasan: String = "Ctrl K") {
    val ket = FyTema.bahasa.cariPerintah
    if (sempit) { FyTombolIkon(FyGambar.Cari, ket, onClick, modifier); return }
    val w = FyTema.warna; val sumber = remember { MutableInteractionSource() }; val disorot by sumber.collectIsHoveredAsState()
    Row(modifier.clickable(sumber, null, role = Role.Button, onClick = onClick).tangan().fyFokus(sumber, 99.dp).background(if (disorot) w.surface2 else w.surface, RoundedCornerShape(99.dp)).defaultMinSize(minHeight = 34.dp).padding(start = 13.dp, end = 8.dp), Arrangement.spacedBy(9.dp), Alignment.CenterVertically) {
        FyIkon(FyGambar.Cari, ukuran = 18.dp, warna = w.ink2); FyTeks(ket, Modifier.padding(end = 14.dp), FyTema.teks.kecil, w.ink2, maksBaris = 1); FyTombolKeyboard(pintasan)
    }
}

/** Palet perintah (Ctrl K): cari lalu Enter. Semua tujuan dan aksi utama aplikasi wajib ada di dalamnya. Satu palet per aplikasi. */
@Composable
fun FyPalet(terbuka: Boolean, onTutup: () -> Unit, perintah: List<FyPerintah>, petunjuk: String = FyTema.bahasa.cariPerintah) {
    if (!terbuka) return
    Dialog(onTutup, sifatLembar()) {
        val w = FyTema.warna; val fokus = remember { FocusRequester() }; val gulir = rememberScrollState()
        var cari by remember { mutableStateOf("") }; var kini by remember { mutableIntStateOf(0) }
        val hasil = remember(cari, perintah) { val q = cari.trim().lowercase().split(' ').filter { it.isNotEmpty() }; perintah.filter { p -> val s = "${p.label} ${p.kelompok} ${p.kata}".lowercase(); q.all { it in s } } }
        LaunchedEffect(Unit) { runCatching { fokus.requestFocus() } }
        LaunchedEffect(cari) { kini = 0; gulir.scrollTo(0) }
        fun pilih(p: FyPerintah) { onTutup(); p.onPilih() }
        Box(Modifier.fillMaxSize().clickable(remember { MutableInteractionSource() }, null, onClick = onTutup), Alignment.TopCenter) {
            CompositionLocalProvider(LocalFyWarnaIsi provides w.ink) {
                Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 84.dp, bottom = 24.dp).widthIn(max = 560.dp).fillMaxWidth().semantics { paneTitle = petunjuk }.fyStiker(w.card, FySudut.l, 6.dp)
                    .clickable(remember { MutableInteractionSource() }, null) { }
                    .onPreviewKeyEvent { e ->
                        if (e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                        when (e.key) {
                            Key.DirectionDown -> if (hasil.isNotEmpty()) kini = (kini + 1) % hasil.size
                            Key.DirectionUp -> if (hasil.isNotEmpty()) kini = (kini - 1 + hasil.size) % hasil.size
                            Key.Enter, Key.NumPadEnter -> hasil.getOrNull(kini)?.let(::pilih)
                            Key.Escape -> onTutup()
                            else -> return@onPreviewKeyEvent false
                        }
                        true
                    }) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp).defaultMinSize(minHeight = 52.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                        FyIkon(FyGambar.Cari, warna = w.ink2)
                        Box(Modifier.weight(1f)) {
                            if (cari.isEmpty()) FyTeks(petunjuk, Modifier.semantics { hideFromAccessibility() }, warna = w.ink3, maksBaris = 1)
                            BasicTextField(cari, { cari = it }, Modifier.fillMaxWidth().focusRequester(fokus).semantics { contentDescription = petunjuk }, textStyle = FyTema.teks.isi.copy(color = w.ink), singleLine = true, cursorBrush = SolidColor(w.blue))
                        }
                        FyTombolKeyboard("Esc")
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(w.line))
                    Column(Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(gulir, flingBehavior = fyLuncur()).padding(8.dp)) {
                        if (hasil.isEmpty()) FyTeks(FyTema.bahasa.tidakKetemu, Modifier.padding(14.dp), warna = w.ink2)
                        hasil.forEachIndexed { i, p ->
                            if (i == 0 || hasil[i - 1].kelompok != p.kelompok) FyTeks(p.kelompok.uppercase(), Modifier.padding(start = 11.dp, top = if (i == 0) 6.dp else 12.dp, bottom = 4.dp), FyTema.teks.label, w.ink3)
                            val sumber = remember(p) { MutableInteractionSource() }; val disorot by sumber.collectIsHoveredAsState()
                            LaunchedEffect(disorot) { if (disorot) kini = i }
                            val bawa = remember(p) { BringIntoViewRequester() }
                            LaunchedEffect(kini == i) { if (kini == i && i > 0) bawa.bringIntoView() }
                            BarisPilih(p.label, p.ikon, p.pintasan, i == kini, w.ink, Modifier.bringIntoViewRequester(bawa).clickable(sumber, null, role = Role.Button) { pilih(p) }.semantics { selected = i == kini }.tangan())
                        }
                    }
                }
            }
        }
    }
}

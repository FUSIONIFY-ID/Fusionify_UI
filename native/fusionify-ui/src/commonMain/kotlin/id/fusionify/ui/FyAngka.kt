package id.fusionify.ui

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToLong

/** Angka utuh dengan pemisah ribuan: 1.250.000 atau 1,250,000. [desimal] = paling banyak angka di belakang koma; nol di ujungnya dibuang. */
fun FyBahasa.angka(nilai: Double, desimal: Int = 0): String {
    val kali = 10.0.pow(desimal).roundToLong(); val n = (abs(nilai) * kali).roundToLong(); val utuh = (n / kali).toString()
    val depan = utuh.reversed().chunked(3).joinToString(ribuan.toString()).reversed()
    val belakang = if (desimal > 0) (n % kali).toString().padStart(desimal, '0').trimEnd('0') else ""
    return (if (nilai < 0 && n > 0) "-" else "") + depan + if (belakang.isNotEmpty()) "$koma$belakang" else ""
}

/** Angka pendek untuk sumbu grafik dan kartu kecil: 1,2rb, 3,4jt, 2M. Di bawah 10.000 ditulis utuh. */
fun FyBahasa.ringkas(nilai: Double): String {
    val a = abs(nilai); if (a < 10_000) return angka(nilai, if (a < 10 && a != floor(a)) 2 else if (a < 100) 1 else 0)
    var k = 0; var v = a / 1000
    while (k < singkatan.lastIndex && v >= 999.5) { v /= 1000; k++ }
    return (if (nilai < 0) "-" else "") + angka(v, if (v < 100) 1 else 0) + singkatan[k]
}

/** Rp1.250.000. Tulis [pendek] untuk sumbu grafik: Rp1,3jt. */
fun FyBahasa.rupiah(nilai: Double, pendek: Boolean = false): String = (if (nilai < 0) "-" else "") + "Rp" + if (pendek) ringkas(abs(nilai)) else angka(abs(nilai))

/** 820 KB, 1,4 MB. Spasinya tidak bisa patah baris. */
fun FyBahasa.ukuranBerkas(byte: Long): String = if (byte < 1024L * 1024) "${(byte / 1024.0).roundToLong().coerceAtLeast(if (byte > 0) 1 else 0)}\u00A0KB" else "${angka(byte / 1024.0 / 1024.0, 1)}\u00A0MB"

/** Garis sumbu dengan angka bulat (kelipatan 1, 2, atau 5), selalu memuat nol. */
internal fun garisSkala(min: Double, maks: Double, kira: Int = 4): List<Double> {
    val a = minOf(min, 0.0); val b = maxOf(maks, 0.0); if (a == b) return listOf(0.0, 1.0)
    val kasar = (b - a) / kira; val pangkat = 10.0.pow(floor(log10(kasar))); val sisa = kasar / pangkat
    val langkah = pangkat * if (sisa <= 1.0000001) 1.0 else if (sisa <= 2.0000001) 2.0 else if (sisa <= 5.0000001) 5.0 else 10.0
    val dari = floor(a / langkah + 1e-9).toLong(); val sampai = ceil(b / langkah - 1e-9).toLong()
    return (dari..sampai).map { it * langkah }
}

/** Persen bulat yang jumlahnya selalu pas 100 (sisa terbesar dibulatkan ke atas). */
internal fun persenPas(nilai: List<Double>): List<Int> {
    val total = nilai.sum(); if (total <= 0) return nilai.map { 0 }
    val pas = nilai.map { it / total * 100 }; val n = pas.map { floor(it + 1e-9).toInt() }.toMutableList()
    pas.indices.sortedByDescending { pas[it] - n[it] }.take((100 - n.sum()).coerceAtLeast(0)).forEach { n[it]++ }
    return n
}

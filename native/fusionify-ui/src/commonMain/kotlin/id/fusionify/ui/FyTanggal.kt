package id.fusionify.ui

import androidx.compose.runtime.Immutable

/** Satu tanggal kalender, tanpa jam dan zona waktu. [bulan] 1 sampai 12. Tulis ke server dengan [iso]. */
@Immutable
data class FyTanggal(val tahun: Int, val bulan: Int, val hari: Int) : Comparable<FyTanggal> {
    init { require(bulan in 1..12 && hari in 1..hariDalamBulan(tahun, bulan)) { "Tanggal tidak ada: $tahun-$bulan-$hari" } }

    override fun compareTo(other: FyTanggal) = compareValuesBy(this, other, { it.tahun }, { it.bulan }, { it.hari })

    /** Hari sejak 1 Januari 1970. Dihitung dari 1 Maret supaya hari kabisat selalu di akhir tahun hitungan. */
    val hariKe: Int get() {
        val t = if (bulan <= 2) tahun - 1 else tahun; val abad = t.floorDiv(400); val sisa = t - abad * 400
        val dalamTahun = (153 * (bulan + if (bulan > 2) -3 else 9) + 2) / 5 + hari - 1
        return abad * 146097 + sisa * 365 + sisa / 4 - sisa / 100 + dalamTahun - 719468
    }

    /** 0 = Minggu sampai 6 = Sabtu */
    val hariPekan: Int get() = (hariKe + 4).mod(7)

    fun tambahHari(n: Int) = dariHari(hariKe + n)

    /** 31 Januari ditambah satu bulan jadi 28 atau 29 Februari, bukan meloncat ke Maret. */
    fun tambahBulan(n: Int): FyTanggal { val b = tahun * 12 + bulan - 1 + n; val t = b.floorDiv(12); val m = b.mod(12) + 1; return FyTanggal(t, m, minOf(hari, hariDalamBulan(t, m))) }

    /** 2027-01-02 */
    val iso: String get() = "${tahun.toString().padStart(4, '0')}-${bulan.toString().padStart(2, '0')}-${hari.toString().padStart(2, '0')}"

    /** 2 Jan 2027 */
    fun pendek(b: FyBahasa) = "$hari ${b.bulan[bulan - 1].take(3)} $tahun"

    /** Sabtu, 2 Januari 2027 */
    fun panjang(b: FyBahasa) = "${b.hari[hariPekan]}, $hari ${b.bulan[bulan - 1]} $tahun"

    companion object {
        fun hariDalamBulan(tahun: Int, bulan: Int) = when (bulan) { 2 -> if (tahun % 4 == 0 && (tahun % 100 != 0 || tahun % 400 == 0)) 29 else 28; 4, 6, 9, 11 -> 30; else -> 31 }

        fun dariHari(n: Int): FyTanggal {
            val z = n + 719468; val abad = z.floorDiv(146097); val h = z - abad * 146097; val t = (h - h / 1460 + h / 36524 - h / 146096) / 365
            val d = h - (365 * t + t / 4 - t / 100); val m = (5 * d + 2) / 153; val bulan = if (m < 10) m + 3 else m - 9
            return FyTanggal(t + abad * 400 + if (bulan <= 2) 1 else 0, bulan, d - (153 * m + 2) / 5 + 1)
        }

        /** null kalau tulisannya bukan tanggal yang ada */
        fun dariIso(teks: String): FyTanggal? = runCatching { val (t, b, h) = teks.trim().split('-').map { it.toInt() }; FyTanggal(t, b, h) }.getOrNull()

        /** Tanggal hari ini di zona waktu perangkat */
        fun hariIni() = tanggalPerangkat()
    }
}

internal expect fun tanggalPerangkat(): FyTanggal

@Immutable
data class FyRentang(val mulai: FyTanggal, val selesai: FyTanggal) {
    init { require(mulai <= selesai) { "Rentang terbalik" } }
    val jumlahHari get() = selesai.hariKe - mulai.hariKe + 1
    fun pendek(b: FyBahasa) = if (mulai == selesai) mulai.pendek(b) else "${mulai.pendek(b)} ${b.sampai} ${selesai.pendek(b)}"
}

/** Pilihan cepat rentang tanggal, mis. untuk laporan. "Hari terakhir" selalu termasuk hari ini. */
enum class FyRentangCepat { HariIni, Kemarin, TujuhHari, TigaPuluhHari, BulanIni, BulanLalu, TahunIni;
    fun hitung(kini: FyTanggal = FyTanggal.hariIni()): FyRentang = when (this) {
        HariIni -> FyRentang(kini, kini)
        Kemarin -> kini.tambahHari(-1).let { FyRentang(it, it) }
        TujuhHari -> FyRentang(kini.tambahHari(-6), kini)
        TigaPuluhHari -> FyRentang(kini.tambahHari(-29), kini)
        BulanIni -> FyRentang(kini.copy(hari = 1), kini)
        BulanLalu -> kini.copy(hari = 1).let { FyRentang(it.tambahBulan(-1), it.tambahHari(-1)) }
        TahunIni -> FyRentang(FyTanggal(kini.tahun, 1, 1), kini)
    }
}

/** Jam 24 jam. */
@Immutable
data class FyWaktu(val jam: Int, val menit: Int) : Comparable<FyWaktu> {
    init { require(jam in 0..23 && menit in 0..59) { "Jam tidak ada: $jam:$menit" } }
    override fun compareTo(other: FyWaktu) = (jam * 60 + menit).compareTo(other.jam * 60 + other.menit)
    /** 09:05 */
    val iso: String get() = "${jam.toString().padStart(2, '0')}:${menit.toString().padStart(2, '0')}"
    /** 09.05 dalam Bahasa Indonesia, 09:05 dalam bahasa lain */
    fun tulis(b: FyBahasa) = if (b === FyBahasa.Indonesia) iso.replace(':', '.') else iso
}

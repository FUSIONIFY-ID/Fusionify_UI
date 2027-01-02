package id.fusionify.ui

import java.util.Calendar

// Calendar, bukan java.time: Android 7 belum punya java.time
internal actual fun tanggalPerangkat(): FyTanggal = Calendar.getInstance().let { FyTanggal(it.get(Calendar.YEAR), it.get(Calendar.MONTH) + 1, it.get(Calendar.DAY_OF_MONTH)) }

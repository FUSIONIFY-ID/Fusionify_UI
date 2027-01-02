package id.fusionify.ui

import java.util.Calendar

internal actual fun tanggalPerangkat(): FyTanggal = Calendar.getInstance().let { FyTanggal(it.get(Calendar.YEAR), it.get(Calendar.MONTH) + 1, it.get(Calendar.DAY_OF_MONTH)) }

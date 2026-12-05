package id.temansehat.app.data.repo

/**
 * Dipanggil setiap kali jadwal obat atau kontrol berubah, supaya pengingat dijadwalkan ulang.
 * Diisi oleh AppContainer dengan mesin pengingat.
 */
fun interface ScheduleChangeListener {
  suspend fun onScheduleChanged()
}

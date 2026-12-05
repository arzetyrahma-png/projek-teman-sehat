package id.temansehat.app.ui.common

import androidx.annotation.StringRes

/** Kejadian sekali jalan dari ViewModel formulir ke layar. */
sealed interface FormEvent {
  /** Data tersimpan atau terhapus: tampilkan [messageRes], lalu tutup formulir. */
  data class Done(@StringRes val messageRes: Int) : FormEvent

  /** Penyimpanan gagal: tampilkan pesan "Data belum tersimpan. Coba simpan lagi." dan tetap di formulir. */
  data object SaveFailed : FormEvent
}

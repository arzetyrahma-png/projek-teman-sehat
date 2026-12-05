package id.temansehat.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.temansehat.app.ui.theme.Dimens
import id.temansehat.app.ui.theme.TemanSehatTheme

/** Tombol utama penuh lebar. [destructive] dipakai untuk aksi hapus dengan warna merah. */
@Composable
fun PrimaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  destructive: Boolean = false,
) {
  val colors =
    if (destructive) {
      ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.error,
        contentColor = MaterialTheme.colorScheme.onError,
      )
    } else {
      ButtonDefaults.buttonColors()
    }
  Button(
    onClick = onClick,
    modifier = modifier.fillMaxWidth().height(Dimens.ButtonHeight),
    enabled = enabled,
    shape = MaterialTheme.shapes.small,
    colors = colors,
  ) {
    Text(text)
  }
}

/** Tombol kedua penuh lebar dengan garis tepi, untuk aksi yang tidak utama. */
@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
  OutlinedButton(
    onClick = onClick,
    modifier = modifier.fillMaxWidth().height(Dimens.ButtonHeight),
    shape = MaterialTheme.shapes.small,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
  ) {
    Text(text)
  }
}

/** Tombol teks dengan target sentuh minimal 48dp. [destructive] mewarnainya merah. */
@Composable
fun TsTextButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  destructive: Boolean = false,
) {
  val color = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
  TextButton(
    onClick = onClick,
    modifier = modifier.heightIn(min = Dimens.MinTouchTarget),
    colors = ButtonDefaults.textButtonColors(contentColor = color),
  ) {
    Text(text)
  }
}

/** Tombol tambah berbentuk kapsul dengan ikon plus, di pojok bawah layar daftar. */
@Composable
fun AddFab(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
  ExtendedFloatingActionButton(
    onClick = onClick,
    modifier = modifier,
    containerColor = MaterialTheme.colorScheme.primary,
    contentColor = MaterialTheme.colorScheme.onPrimary,
    shape = MaterialTheme.shapes.small,
    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
    text = { Text(text) },
  )
}

@Preview(showBackground = true)
@Composable
private fun PrimaryButtonPreview() {
  TemanSehatTheme {
    PrimaryButton(text = "Tandai sudah diminum", onClick = {})
  }
}

@Preview(showBackground = true)
@Composable
private fun PrimaryButtonDestructivePreview() {
  TemanSehatTheme {
    PrimaryButton(text = "Hapus obat", onClick = {}, destructive = true)
  }
}

@Preview(showBackground = true)
@Composable
private fun SecondaryButtonPreview() {
  TemanSehatTheme {
    SecondaryButton(text = "Tambah waktu", onClick = {})
  }
}

@Preview(showBackground = true)
@Composable
private fun TsTextButtonPreview() {
  TemanSehatTheme {
    TsTextButton(text = "Batal", onClick = {})
  }
}

@Preview(showBackground = true)
@Composable
private fun TsTextButtonDestructivePreview() {
  TemanSehatTheme {
    TsTextButton(text = "Hapus", onClick = {}, destructive = true)
  }
}

@Preview(showBackground = true)
@Composable
private fun AddFabPreview() {
  TemanSehatTheme {
    AddFab(text = "Tambah obat", onClick = {})
  }
}

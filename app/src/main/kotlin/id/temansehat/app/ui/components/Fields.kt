package id.temansehat.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.temansehat.app.R
import id.temansehat.app.core.IdFormat
import id.temansehat.app.ui.theme.Dimens
import id.temansehat.app.ui.theme.TemanSehatTheme
import java.time.LocalDate
import java.time.LocalTime

/**
 * Kolom teks dengan label di atas. [placeholder] hanya contoh format.
 * Isi [helper] untuk bantuan di bawah kolom, atau [error] untuk galat yang menggantikannya.
 */
@Composable
fun LabeledTextField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  placeholder: String? = null,
  helper: String? = null,
  error: String? = null,
  optional: Boolean = false,
  keyboardType: KeyboardType = KeyboardType.Text,
  singleLine: Boolean = true,
  minLines: Int = 1,
  suffix: String? = null,
  imeAction: ImeAction = ImeAction.Next,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    FieldLabel(label = label, optional = optional)
    Spacer(Modifier.height(Dimens.SmallGap))
    OutlinedTextField(
      value = value,
      onValueChange = onValueChange,
      modifier = Modifier.fillMaxWidth(),
      textStyle = MaterialTheme.typography.bodyLarge,
      placeholder =
        if (placeholder != null) {
          { ExampleText(placeholder) }
        } else {
          null
        },
      suffix =
        if (suffix != null) {
          { Text(suffix, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else {
          null
        },
      isError = error != null,
      singleLine = singleLine,
      minLines = minLines,
      keyboardOptions =
        KeyboardOptions(
          keyboardType = keyboardType,
          imeAction = imeAction,
          capitalization =
            if (keyboardType == KeyboardType.Text) KeyboardCapitalization.Sentences else KeyboardCapitalization.None,
        ),
      shape = MaterialTheme.shapes.small,
    )
    FieldSupport(helper = helper, error = error)
  }
}

/**
 * Kolom tanggal yang seluruh area-nya membuka DatePicker. [onClear] muncul sebagai tombol Hapus
 * hanya jika kolom [optional], sudah berisi tanggal, dan [onClear] diberikan.
 */
@Composable
fun DateField(
  label: String,
  date: LocalDate?,
  onDateChange: (LocalDate) -> Unit,
  modifier: Modifier = Modifier,
  helper: String? = null,
  error: String? = null,
  optional: Boolean = false,
  onClear: (() -> Unit)? = null,
) {
  var showPicker by rememberSaveable { mutableStateOf(false) }

  Column(modifier = modifier.fillMaxWidth()) {
    FieldLabel(label = label, optional = optional)
    Spacer(Modifier.height(Dimens.SmallGap))
    PickerField(
      text = date?.let { IdFormat.date(it) }.orEmpty(),
      placeholder = stringResource(R.string.pick_date),
      icon = Icons.Outlined.CalendarToday,
      clickLabel = label,
      isError = error != null,
      onClick = { showPicker = true },
      modifier = Modifier.fillMaxWidth(),
    )
    FieldSupport(helper = helper, error = error)
    if (optional && date != null && onClear != null) {
      TsTextButton(text = stringResource(R.string.action_delete), onClick = onClear)
    }
  }

  if (showPicker) {
    val state =
      rememberDatePickerState(
        initialSelectedDateMillis = date?.let { IdFormat.dateToPickerMillis(it) },
      )
    DatePickerDialog(
      onDismissRequest = { showPicker = false },
      confirmButton = {
        TsTextButton(
          text = stringResource(R.string.dialog_ok),
          onClick = {
            state.selectedDateMillis?.let { onDateChange(IdFormat.dateFromPickerMillis(it)) }
            showPicker = false
          },
        )
      },
      dismissButton = {
        TsTextButton(text = stringResource(R.string.action_cancel), onClick = { showPicker = false })
      },
    ) {
      DatePicker(state = state)
    }
  }
}

/**
 * Kolom jam yang membuka TimePicker 24 jam saat diketuk. [onRemove] menampilkan tombol Hapus di sebelahnya.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeField(
  time: LocalTime,
  onTimeChange: (LocalTime) -> Unit,
  modifier: Modifier = Modifier,
  onRemove: (() -> Unit)? = null,
  error: String? = null,
) {
  var showPicker by rememberSaveable { mutableStateOf(false) }

  Column(modifier = modifier.fillMaxWidth()) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      PickerField(
        text = IdFormat.time(time),
        placeholder = stringResource(R.string.pick_time),
        icon = Icons.Outlined.Alarm,
        clickLabel = stringResource(R.string.pick_time),
        isError = error != null,
        onClick = { showPicker = true },
        modifier = Modifier.weight(1f),
        textStyle = MaterialTheme.typography.titleMedium,
      )
      if (onRemove != null) {
        Spacer(Modifier.width(8.dp))
        TsTextButton(text = stringResource(R.string.action_delete), onClick = onRemove)
      }
    }
    FieldSupport(helper = null, error = error)
  }

  if (showPicker) {
    val state =
      rememberTimePickerState(
        initialHour = time.hour,
        initialMinute = time.minute,
        is24Hour = true,
      )
    AlertDialog(
      onDismissRequest = { showPicker = false },
      title = { Text(stringResource(R.string.pick_time)) },
      text = { TimePicker(state = state) },
      confirmButton = {
        TsTextButton(
          text = stringResource(R.string.dialog_ok),
          onClick = {
            onTimeChange(LocalTime.of(state.hour, state.minute))
            showPicker = false
          },
        )
      },
      dismissButton = {
        TsTextButton(text = stringResource(R.string.action_cancel), onClick = { showPicker = false })
      },
    )
  }
}

/**
 * Pilihan satu dari beberapa opsi dengan tombol radio. Seluruh baris bisa diketuk.
 */
@Composable
fun <T> ChoiceField(
  label: String,
  options: List<Pair<T, String>>,
  selected: T?,
  onSelect: (T) -> Unit,
  modifier: Modifier = Modifier,
  error: String? = null,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    FieldLabel(label = label, optional = false)
    Column(modifier = Modifier.selectableGroup()) {
      options.forEach { (value, text) ->
        val isSelected = value == selected
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .heightIn(min = 56.dp)
              .selectable(
                selected = isSelected,
                role = Role.RadioButton,
                onClick = { onSelect(value) },
              ),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          RadioButton(selected = isSelected, onClick = null)
          Spacer(Modifier.width(8.dp))
          Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
    FieldSupport(helper = null, error = error)
  }
}

/** Label di atas kolom isian. Kolom yang [optional] diberi "(tidak wajib)". */
@Composable
private fun FieldLabel(label: String, optional: Boolean) {
  Text(
    text = if (optional) stringResource(R.string.optional_suffix, label) else label,
    style = MaterialTheme.typography.labelMedium,
    color = MaterialTheme.colorScheme.onSurface,
  )
}

/** Teks bantuan di bawah kolom. Jika ada galat, galat yang tampil dan bantuan disembunyikan. */
@Composable
private fun FieldSupport(helper: String?, error: String?) {
  if (error != null) {
    Text(
      text = error,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.error,
      modifier = Modifier.padding(top = Dimens.SmallGap),
    )
  } else if (helper != null) {
    Text(
      text = helper,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(top = Dimens.SmallGap),
    )
  }
}

/** Teks contoh di dalam kolom, dipakai sebagai placeholder. */
@Composable
private fun ExampleText(text: String) {
  Text(
    text = text,
    style = MaterialTheme.typography.bodyLarge,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
  )
}

/**
 * Kolom hanya-baca yang seluruh area-nya bisa diketuk. Bentuknya sama dengan kolom teks,
 * supaya tanggal dan jam tidak terlihat seperti tombol.
 * Pembaca layar membaca isi kolom (atau teks contohnya), bukan "nonaktif".
 */
@Composable
private fun PickerField(
  text: String,
  placeholder: String,
  icon: ImageVector,
  clickLabel: String,
  isError: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
) {
  val scheme = MaterialTheme.colorScheme
  Box(modifier = modifier) {
    OutlinedTextField(
      value = text,
      onValueChange = {},
      modifier = Modifier.fillMaxWidth().clearAndSetSemantics {},
      enabled = false,
      textStyle = textStyle,
      placeholder = { ExampleText(placeholder) },
      trailingIcon = { Icon(imageVector = icon, contentDescription = null) },
      isError = isError,
      shape = MaterialTheme.shapes.small,
      colors =
        OutlinedTextFieldDefaults.colors(
          disabledTextColor = scheme.onSurface,
          disabledBorderColor = if (isError) scheme.error else scheme.outline,
          disabledPlaceholderColor = scheme.onSurfaceVariant,
          disabledTrailingIconColor = scheme.onSurface,
          disabledContainerColor = Color.Transparent,
        ),
    )
    Box(
      modifier =
        Modifier
          .matchParentSize()
          .clickable(role = Role.Button, onClickLabel = clickLabel, onClick = onClick)
          .semantics { contentDescription = text.ifEmpty { placeholder } },
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun LabeledTextFieldPreview() {
  TemanSehatTheme {
    LabeledTextField(
      label = "Nama lengkap",
      value = "",
      onValueChange = {},
      placeholder = "Contoh: Maria Tambunan",
      helper = "Nama ini dipakai untuk menyapa Anda.",
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun LabeledTextFieldErrorPreview() {
  TemanSehatTheme {
    LabeledTextField(
      label = "Poli tujuan",
      value = "",
      onValueChange = {},
      helper = "Misalnya Poli Penyakit Dalam.",
      error = "Bagian ini perlu diisi.",
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun LabeledTextFieldOptionalSuffixPreview() {
  TemanSehatTheme {
    LabeledTextField(
      label = "Nomor telepon",
      value = "081234567890",
      onValueChange = {},
      optional = true,
      keyboardType = KeyboardType.Number,
      imeAction = ImeAction.Done,
      helper = "Boleh dikosongkan.",
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun DateFieldPreview() {
  TemanSehatTheme {
    DateField(
      label = "Tanggal mulai",
      date = LocalDate.of(2026, 12, 3),
      onDateChange = {},
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun DateFieldEmptyOptionalPreview() {
  TemanSehatTheme {
    DateField(
      label = "Tanggal selesai",
      date = null,
      onDateChange = {},
      optional = true,
      helper = "Kosongkan jika obat diminum terus.",
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun TimeFieldPreview() {
  TemanSehatTheme {
    TimeField(
      time = LocalTime.of(7, 0),
      onTimeChange = {},
      onRemove = {},
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun ChoiceFieldPreview() {
  TemanSehatTheme {
    ChoiceField(
      label = "Jenis pasien",
      options = listOf("bpjs" to "BPJS Kesehatan", "umum" to "Umum"),
      selected = "bpjs",
      onSelect = {},
    )
  }
}

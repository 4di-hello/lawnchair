package app.lawnchair.backup.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.android.launcher3.R

/**
 * Fork: asks whether to restore anyway when the current state could not be saved first (see
 * [app.lawnchair.backup.SafetyBackup]), since the restore could not be undone then.
 */
@Composable
internal fun SafetyBackupFailedDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onConfirm,
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(text = stringResource(id = R.string.safety_backup_restore_anyway))
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(text = stringResource(id = android.R.string.cancel))
            }
        },
        title = {
            Text(text = stringResource(id = R.string.safety_backup_failed_title))
        },
        text = {
            Text(text = stringResource(id = R.string.safety_backup_failed_text))
        },
    )
}

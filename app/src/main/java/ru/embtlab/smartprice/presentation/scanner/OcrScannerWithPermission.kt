package ru.embtlab.smartprice.presentation.scanner

import android.Manifest
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import ru.embtlab.smartprice.domain.model.ocr.ParsedPriceTag

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun OcrScannerWithPermission(
    onParsed: (ParsedPriceTag) -> Unit,
    onClose: () -> Unit
) {
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    if (cameraPermissionState.status.isGranted) {
        CameraOcrScanner(
            onParsed = onParsed,
            onClose = onClose
        )
    } else {
        AlertDialog(
            onDismissRequest = onClose,
            title = { Text("Требуется доступ к камере") },
            text = { Text("Разрешите приложению использовать камеру для распознавания ценников.") },
            confirmButton = {
                Button(onClick = { cameraPermissionState.launchPermissionRequest() }) {
                    Text("Разрешить")
                }
            },
            dismissButton = {
                TextButton(onClick = onClose) {
                    Text("Отмена")
                }
            }
        )
    }
}
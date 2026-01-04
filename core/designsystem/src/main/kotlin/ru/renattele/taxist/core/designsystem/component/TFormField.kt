package ru.renattele.taxist.core.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import ru.renattele.taxist.core.designsystem.theme.TTheme

@Composable
fun TFormField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  modifier: Modifier = Modifier,
  placeholder: String? = null,
  isPassword: Boolean = false,
  minLines: Int = 1,
  maxLines: Int = 1,
  enabled: Boolean = true,
  supportingText: String? = null,
  isError: Boolean = false
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    placeholder = placeholder?.let {
      {
        Text(
          text = it,
          color = TTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
      }
    },
    visualTransformation = if (isPassword) {
      PasswordVisualTransformation()
    } else {
      VisualTransformation.None
    },
    modifier = modifier.fillMaxWidth(),
    minLines = minLines,
    maxLines = maxLines,
    enabled = enabled,
    isError = isError,
    supportingText = supportingText?.let { { Text(it) } },
    shape = TTheme.shapes.medium,
    colors = OutlinedTextFieldDefaults.colors(
      focusedBorderColor = TTheme.colorScheme.primary,
      unfocusedBorderColor = TTheme.colorScheme.outline,
      focusedContainerColor = TTheme.colorScheme.surface,
      unfocusedContainerColor = TTheme.colorScheme.surface
    )
  )
}

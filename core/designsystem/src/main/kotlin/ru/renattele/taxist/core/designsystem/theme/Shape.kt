package ru.renattele.taxist.core.designsystem.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

val ExpressiveShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

object ExpressiveShapeTokens {
  val BottomSheetTop: Shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
  val BottomSheetTopMedium: Shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
  val Pill: Shape = RoundedCornerShape(50)
  val FullyRounded: Shape = CircleShape
  val AsymmetricDiagonalStart: Shape = RoundedCornerShape(
    topStart = 32.dp, topEnd = 8.dp, bottomEnd = 32.dp, bottomStart = 8.dp
  )
  val AsymmetricDiagonalEnd: Shape = RoundedCornerShape(
    topStart = 8.dp, topEnd = 32.dp, bottomEnd = 8.dp, bottomStart = 32.dp
  )
  val AsymmetricTopHeavy: Shape = RoundedCornerShape(
    topStart = 28.dp, topEnd = 28.dp, bottomEnd = 8.dp, bottomStart = 8.dp
  )
  val AsymmetricBottomHeavy: Shape = RoundedCornerShape(
    topStart = 8.dp, topEnd = 8.dp, bottomEnd = 28.dp, bottomStart = 28.dp
  )
  val NavIndicator: Shape = RoundedCornerShape(16.dp)

  val StackedCard: Shape = RoundedCornerShape(
    topStart = 20.dp, topEnd = 20.dp, bottomEnd = 12.dp, bottomStart = 12.dp
  )

  val InputField: Shape = RoundedCornerShape(12.dp)

  val Snackbar: Shape = RoundedCornerShape(8.dp)

  val Tooltip: Shape = RoundedCornerShape(8.dp)

  val Fab: Shape = RoundedCornerShape(24.dp)
  val ExtendedFab: Shape = RoundedCornerShape(20.dp)

}

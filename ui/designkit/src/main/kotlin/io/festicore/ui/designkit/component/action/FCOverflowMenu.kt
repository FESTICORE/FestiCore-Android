package io.festicore.ui.designkit.component.action

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import io.festicore.ui.designkit.tokens.FestiCoreSemanticColor
import io.festicore.ui.designkit.tokens.FestiCoreSpacing
import io.festicore.ui.designkit.tokens.FestiCoreTextStyle
import io.festicore.ui.designkit.typography.textStyle

private val MenuWidth = 220.dp
private val ItemHeight = 48.dp
private val MenuRadius = 14.dp
private val MenuVerticalPadding = 6.dp
private val Line = 1.dp
private val IconSize = 20.dp

data class FCOverflowMenuItem(
    val title: String,
    /** 되돌릴 수 없는 동작. 위에 구분선을 두고 빨간 글자로 보인다. */
    val isDestructive: Boolean = false,
    @param:DrawableRes val icon: Int? = null,
    val onClick: () -> Unit,
)

/** Figma Overflow Menu. 부모 아래 끝에 맞춰 띄우고, 바깥을 누르면 [onDismiss]를 부른다. */
@Composable
fun FCOverflowMenu(
    items: List<FCOverflowMenuItem>,
    offset: IntOffset,
    onDismiss: () -> Unit,
) {
    val shape = RoundedCornerShape(MenuRadius)
    Popup(alignment = Alignment.TopEnd, offset = offset, onDismissRequest = onDismiss, properties = PopupProperties(focusable = true)) {
        Column(
            modifier =
                Modifier
                    .width(MenuWidth)
                    .clip(shape)
                    .background(FestiCoreSemanticColor.backgroundElevated.color)
                    .border(Line, FestiCoreSemanticColor.lineNormal.color, shape)
                    .padding(vertical = MenuVerticalPadding),
        ) {
            items.forEach { item ->
                if (item.isDestructive) {
                    Box(Modifier.fillMaxWidth().height(Line).background(FestiCoreSemanticColor.lineNormal.color))
                }
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = ItemHeight)
                            .clickable(role = Role.Button) {
                                onDismiss()
                                item.onClick()
                            }.padding(horizontal = FestiCoreSpacing.paddingP16, vertical = FestiCoreSpacing.paddingP12),
                    horizontalArrangement = Arrangement.spacedBy(FestiCoreSpacing.paddingP12),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val color =
                        if (item.isDestructive) FestiCoreSemanticColor.statusNegative else FestiCoreSemanticColor.labelStrong
                    item.icon?.let {
                        val tint = if (item.isDestructive) color else FestiCoreSemanticColor.labelNormal
                        Image(
                            painterResource(it),
                            contentDescription = null,
                            Modifier.size(IconSize),
                            colorFilter = ColorFilter.tint(tint.color),
                        )
                    }
                    BasicText(text = item.title, style = FestiCoreTextStyle.baseSubheadlineMedium.textStyle.copy(color = color.color))
                }
            }
        }
    }
}

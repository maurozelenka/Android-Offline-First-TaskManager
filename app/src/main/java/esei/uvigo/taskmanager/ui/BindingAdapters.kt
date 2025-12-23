package esei.uvigo.taskmanager.ui

import android.content.res.ColorStateList
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.google.android.material.chip.Chip
import esei.uvigo.taskmanager.R
import esei.uvigo.taskmanager.model.Category

object BindingAdapters {

    @JvmStatic
    @BindingAdapter("app:categoryStyle")
    fun setCategoryStyle(chip: Chip, category: Category?) {
        val context = chip.context

        val (colorRes, iconRes) = when (category) {
            Category.URGENT -> Pair(R.color.md_theme_light_error, android.R.drawable.stat_notify_error)
            Category.WORK -> Pair(R.color.md_theme_light_primary, android.R.drawable.ic_menu_agenda)
            Category.PERSONAL -> Pair(R.color.md_theme_light_tertiary, android.R.drawable.ic_menu_my_calendar)
            else -> Pair(R.color.md_theme_light_outline, android.R.drawable.ic_menu_info_details)
        }

        val color = ContextCompat.getColor(context, colorRes)

        chip.setTextColor(color)
        chip.chipIconTint = ColorStateList.valueOf(color)
        chip.chipStrokeColor = ColorStateList.valueOf(color)
        chip.chipStrokeWidth = 2f

        chip.setChipIconResource(iconRes)
    }
}
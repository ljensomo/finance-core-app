package com.financecore.app

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.ui.graphics.Color
import com.financecore.app.data.local.entity.CategoryEntity
import com.financecore.app.ui.util.CategoryVisuals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CategoryVisualsTest {

    @Test
    fun resolves_icon_from_fontawesome_class_first() {
        val category = CategoryEntity(
            uuid = "c-1",
            type = 2,
            name = "Miscellaneous",
            icon = "fa-solid fa-utensils",
            updatedAt = "2026-12-23T00:00:00Z",
        )
        assertEquals(Icons.Rounded.Restaurant, CategoryVisuals.resolveIcon(category))
    }

    @Test
    fun falls_back_to_category_name_keywords_when_icon_missing() {
        val transport = CategoryEntity(
            uuid = "c-2",
            type = 2,
            name = "Grab & Commute",
            icon = null,
            updatedAt = "2026-12-23T00:00:00Z",
        )
        val salary = CategoryEntity(
            uuid = "c-3",
            type = 1,
            name = "Monthly Salary",
            icon = null,
            updatedAt = "2026-12-23T00:00:00Z",
        )
        val generic = CategoryEntity(
            uuid = "c-4",
            type = 2,
            name = "Other Stuff",
            icon = null,
            updatedAt = "2026-12-23T00:00:00Z",
        )

        assertEquals(Icons.Rounded.DirectionsCar, CategoryVisuals.resolveIcon(transport))
        assertEquals(Icons.Rounded.Payments, CategoryVisuals.resolveIcon(salary))
        assertEquals(Icons.Rounded.LocalOffer, CategoryVisuals.resolveIcon(generic))
        assertEquals(Icons.Rounded.Category, CategoryVisuals.resolveIcon(null))
    }

    @Test
    fun parses_short_and_full_hex_colors() {
        assertEquals(Color(0xFF4F46E5), CategoryVisuals.parseHexColor("#4F46E5"))
        assertEquals(Color(0xFFFF00AA), CategoryVisuals.parseHexColor("#f0a"))
        assertNull(CategoryVisuals.parseHexColor("not-a-hex"))
    }
}

package com.financecore.app.ui.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsTransit
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalBar
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import com.financecore.app.data.local.entity.CategoryEntity
import com.financecore.app.ui.theme.financeColors
import java.util.Locale

data class CategoryBadgeStyle(
    val icon: ImageVector,
    val containerColor: Color,
    val contentColor: Color,
)

object CategoryVisuals {

    @Composable
    fun resolveBadgeStyle(category: CategoryEntity?, fallbackType: Int): CategoryBadgeStyle {
        val isIncome = (category?.type ?: fallbackType) == 1
        val defaultAccent = if (isIncome) MaterialTheme.financeColors.income else MaterialTheme.financeColors.expense
        val defaultContainer = if (isIncome) MaterialTheme.financeColors.incomeContainer else MaterialTheme.financeColors.expenseContainer

        val parsedColor = parseHexColor(category?.color)
        val isSurfaceDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

        val (contentColor, containerColor) = if (parsedColor != null && isReadableOnSurface(parsedColor, isSurfaceDark)) {
            parsedColor to parsedColor.copy(alpha = if (isSurfaceDark) 0.22f else 0.14f)
        } else {
            defaultAccent to defaultContainer
        }

        return CategoryBadgeStyle(
            icon = resolveIcon(category),
            containerColor = containerColor,
            contentColor = contentColor,
        )
    }

    fun resolveIcon(category: CategoryEntity?): ImageVector {
        if (category == null) return Icons.Rounded.Category

        fromFontAwesome(category.icon)?.let { return it }
        fromCategoryName(category.name)?.let { return it }

        return Icons.Rounded.LocalOffer
    }

    fun parseHexColor(hex: String?): Color? {
        val clean = hex?.trim()?.removePrefix("#") ?: return null
        val expanded = when (clean.length) {
            3 -> clean.map { "$it$it" }.joinToString("")
            6 -> clean
            else -> return null
        }
        val rgb = expanded.toLongOrNull(16) ?: return null
        return Color((0xFF000000L or rgb).toInt())
    }

    private fun isReadableOnSurface(color: Color, isSurfaceDark: Boolean): Boolean {
        val lum = color.luminance()
        return if (isSurfaceDark) lum > 0.12f else lum < 0.85f
    }

    private fun fromFontAwesome(rawIcon: String?): ImageVector? {
        if (rawIcon.isNullOrBlank()) return null

        val token = rawIcon
            .lowercase(Locale.ROOT)
            .split(Regex("\\s+"))
            .lastOrNull { it.startsWith("fa-") && it !in setOf("fa-solid", "fa-regular", "fa-brands", "fa-light") }
            ?.removePrefix("fa-")
            ?: rawIcon.trim().lowercase(Locale.ROOT).removePrefix("fa-")

        return when (token) {
            "utensils", "bowl-food", "burger", "pizza-slice", "carrot", "apple-whole", "ice-cream", "plate-wheat" ->
                Icons.Rounded.Restaurant
            "mug-hot", "mug-saucer", "coffee" -> Icons.Rounded.LocalCafe
            "wine-glass", "martini-glass", "beer-mug-empty" -> Icons.Rounded.LocalBar

            "cart-shopping", "shopping-cart", "basket-shopping" -> Icons.Rounded.ShoppingCart
            "bag-shopping", "shopping-bag" -> Icons.Rounded.ShoppingBag
            "shirt", "socks" -> Icons.Rounded.Checkroom

            "car", "car-side", "taxi", "motorcycle", "bicycle" -> Icons.Rounded.DirectionsCar
            "bus", "train", "subway", "tram" -> Icons.Rounded.DirectionsTransit
            "gas-pump" -> Icons.Rounded.LocalGasStation
            "plane", "plane-departure" -> Icons.Rounded.Flight
            "suitcase", "suitcase-rolling" -> Icons.Rounded.Luggage

            "house", "home", "building" -> Icons.Rounded.Home
            "hotel", "bed", "couch" -> Icons.Rounded.Hotel
            "bolt", "plug" -> Icons.Rounded.Bolt
            "lightbulb" -> Icons.Rounded.Lightbulb
            "droplet", "faucet" -> Icons.Rounded.WaterDrop
            "wifi", "globe" -> Icons.Rounded.Wifi
            "phone", "mobile", "mobile-screen", "mobile-screen-button" -> Icons.Rounded.PhoneAndroid

            "heart", "shield-heart" -> Icons.Rounded.Favorite
            "heart-pulse", "stethoscope", "hospital", "syringe", "kit-medical" -> Icons.Rounded.MedicalServices
            "pills", "capsules" -> Icons.Rounded.Medication
            "dumbbell", "person-running" -> Icons.Rounded.FitnessCenter

            "wallet" -> Icons.Rounded.AccountBalanceWallet
            "money-bill", "money-bill-wave", "money-bill-1", "money-bill-transfer", "hand-holding-dollar", "sack-dollar", "coins" ->
                Icons.Rounded.Payments
            "piggy-bank" -> Icons.Rounded.Savings
            "credit-card" -> Icons.Rounded.CreditCard
            "landmark", "building-columns", "scale-balanced" -> Icons.Rounded.AccountBalance
            "receipt", "file-invoice", "file-invoice-dollar", "file-lines", "file-alt" -> Icons.Rounded.ReceiptLong
            "chart-line", "chart-pie", "chart-simple", "chart-area", "arrow-trend-up", "arrow-up-right-dots" ->
                Icons.Rounded.TrendingUp

            "briefcase" -> Icons.Rounded.Work
            "laptop" -> Icons.Rounded.Laptop
            "desktop", "computer", "headphones", "camera" -> Icons.Rounded.Devices
            "graduation-cap", "school" -> Icons.Rounded.School
            "book", "book-open" -> Icons.Rounded.MenuBook

            "gamepad", "dice", "puzzle-piece" -> Icons.Rounded.SportsEsports
            "film", "tv", "video" -> Icons.Rounded.Movie
            "ticket" -> Icons.Rounded.ConfirmationNumber
            "music", "guitar" -> Icons.Rounded.MusicNote
            "gift" -> Icons.Rounded.CardGiftcard
            "paw", "dog", "cat" -> Icons.Rounded.Pets
            "user", "users", "user-gear", "child", "baby" -> Icons.Rounded.Person

            "wrench", "screwdriver-wrench", "hammer" -> Icons.Rounded.Build
            "shield", "shield-halved" -> Icons.Rounded.Shield
            "star" -> Icons.Rounded.Star
            "compass", "map-location-dot" -> Icons.Rounded.Explore
            "tag", "tags", "bookmark" -> Icons.Rounded.LocalOffer
            else -> null
        }
    }

    private fun fromCategoryName(rawName: String): ImageVector? {
        val name = rawName.lowercase(Locale.ROOT)
        return when {
            name.containsAny("coffee", "cafe", "tea", "boba", "milk tea") -> Icons.Rounded.LocalCafe
            name.containsAny("grocery", "groceries", "supermarket", "mart", "market") -> Icons.Rounded.ShoppingCart
            name.containsAny("food", "dining", "meal", "lunch", "dinner", "breakfast", "snack", "eat", "restaurant") ->
                Icons.Rounded.Restaurant
            name.containsAny("drink", "bar", "alcohol", "beer", "wine") -> Icons.Rounded.LocalBar

            name.containsAny("gas", "fuel", "petrol", "diesel") -> Icons.Rounded.LocalGasStation
            name.containsAny("flight", "airline", "airport", "travel", "trip", "vacation") -> Icons.Rounded.Flight
            name.containsAny("hotel", "lodging", "airbnb", "stay") -> Icons.Rounded.Hotel
            name.containsAny("bus", "train", "mrt", "lrt", "transit", "jeep") -> Icons.Rounded.DirectionsTransit
            name.containsAny("transport", "commute", "car", "auto", "grab", "taxi", "uber", "parking", "toll") ->
                Icons.Rounded.DirectionsCar

            name.containsAny("electric", "power", "meralco") -> Icons.Rounded.Bolt
            name.containsAny("water") -> Icons.Rounded.WaterDrop
            name.containsAny("internet", "wifi", "fiber", "broadband") -> Icons.Rounded.Wifi
            name.containsAny("phone", "mobile", "load", "data", "telecom") -> Icons.Rounded.PhoneAndroid
            name.containsAny("rent", "house", "home", "housing", "mortgage", "condo", "association") -> Icons.Rounded.Home
            name.containsAny("utility", "utilities", "bill", "invoice", "tax") -> Icons.Rounded.ReceiptLong

            name.containsAny("pharmacy", "medicine", "meds", "drug") -> Icons.Rounded.Medication
            name.containsAny("health", "medical", "doctor", "dental", "clinic", "hospital") -> Icons.Rounded.MedicalServices
            name.containsAny("gym", "fitness", "workout", "sport") -> Icons.Rounded.FitnessCenter

            name.containsAny("clothes", "clothing", "wardrobe", "apparel", "shoe", "fashion") -> Icons.Rounded.Checkroom
            name.containsAny("shop", "shopping", "lazada", "shopee", "amazon", "store", "personal care") ->
                Icons.Rounded.ShoppingBag

            name.containsAny("salary", "payroll", "paycheck", "wage", "income", "bonus", "allowance", "stipend") ->
                Icons.Rounded.Payments
            name.containsAny("freelance", "client", "business", "work", "side hustle", "commission") ->
                Icons.Rounded.Work
            name.containsAny("saving", "savings", "emergency fund") -> Icons.Rounded.Savings
            name.containsAny("invest", "stock", "crypto", "dividend", "interest", "bank") -> Icons.Rounded.TrendingUp
            name.containsAny("loan", "debt", "credit card") -> Icons.Rounded.CreditCard
            name.containsAny("insurance") -> Icons.Rounded.Shield

            name.containsAny("tuition", "school", "education", "course", "class") -> Icons.Rounded.School
            name.containsAny("book", "stationery") -> Icons.Rounded.MenuBook
            name.containsAny("tech", "gadget", "laptop", "computer", "software", "app", "subscription") ->
                Icons.Rounded.Devices
            name.containsAny("game", "gaming") -> Icons.Rounded.SportsEsports
            name.containsAny("movie", "cinema", "netflix", "streaming", "entertainment") -> Icons.Rounded.Movie
            name.containsAny("music", "spotify", "concert") -> Icons.Rounded.MusicNote

            name.containsAny("gift", "charity", "donation", "tithe", "event", "birthday") -> Icons.Rounded.CardGiftcard
            name.containsAny("pet", "dog", "cat", "vet") -> Icons.Rounded.Pets
            name.containsAny("repair", "maintenance", "hardware") -> Icons.Rounded.Build
            else -> null
        }
    }

    private fun String.containsAny(vararg keywords: String): Boolean =
        keywords.any { contains(it) }
}

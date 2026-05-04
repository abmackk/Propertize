package com.propertize.app.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

@Composable
fun Modifier.propertyCardSemantics(
    title: String,
    price: String,
    location: String,
    propertyType: String
): Modifier {
    return this.semantics {
        contentDescription = "$title, $propertyType at $price in $location"
    }
}

@Composable
fun Modifier.buttonSemantics(
    label: String,
    hint: String? = null
): Modifier {
    return this.semantics {
        contentDescription = hint ?: label
    }
}

@Composable
fun Modifier.imageSemantics(
    description: String,
    isDecorative: Boolean = false
): Modifier {
    return this.semantics {
        if (isDecorative) {
            contentDescription = ""
        } else {
            this.contentDescription = description
        }
    }
}

object ContentDescriptions {
    const val BACK_BUTTON = "Go back"
    const val CLOSE_BUTTON = "Close"
    const val MENU_BUTTON = "Open menu"
    const val SEARCH_BUTTON = "Search"
    const val FILTER_BUTTON = "Filter properties"
    const val SORT_BUTTON = "Sort properties"
    const val FAVORITE_BUTTON = "Add to favorites"
    const val FAVORITED_BUTTON = "Remove from favorites"
    const val SHARE_BUTTON = "Share property"
    const val CALL_BUTTON = "Call broker"
    const val WHATSAPP_BUTTON = "Message on WhatsApp"
    const val CHAT_BUTTON = "Chat with broker"
    const val MAP_MARKER = "Property location on map"
    const val PROPERTY_IMAGE = "Property image"
    const val FLOOR_PLAN = "Floor plan"
    const val RATING_STAR = "Rating star"
}

object TestTags {
    const val PROPERTY_CARD = "property_card"
    const val SEARCH_BAR = "search_bar"
    const val FILTER_CHIP = "filter_chip"
    const val PROPERTY_IMAGE_CAROUSEL = "property_image_carousel"
    const val BROKER_CARD = "broker_card"
    const val CALL_BUTTON = "call_button"
    const val WHATSAPP_BUTTON = "whatsapp_button"
    const val SHARE_BUTTON = "share_button"
    const val FAVORITE_BUTTON = "favorite_button"
    const val PRICE_TEXT = "price_text"
    const val LOCATION_TEXT = "location_text"
    const val DESCRIPTION_TEXT = "description_text"
}

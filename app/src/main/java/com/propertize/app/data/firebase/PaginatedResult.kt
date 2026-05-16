package com.propertize.app.data.firebase

import com.google.firebase.firestore.DocumentSnapshot
import com.propertize.app.data.model.PropertyDto

data class PaginatedResult(
    val properties: List<PropertyDto>,
    val lastDocument: DocumentSnapshot?,
    val hasMore: Boolean = true
)

package com.bulkemailsend.gboxmail360.data

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id

@Entity
data class EmailTemplate(
    @Id var id: Long = 0,
    var name: String = "",
    var htmlContent: String = "",
    var attachmentPaths: String = "", // Comma-separated file paths
    var createdAt: Long = System.currentTimeMillis(),
    var updatedAt: Long = System.currentTimeMillis()
)

package com.bulkemailsend.gboxmail360.data

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import io.objectbox.relation.ToMany

@Entity
data class ContactList(
    @Id var id: Long = 0,
    var name: String = "",
    var createdAt: Long = System.currentTimeMillis(),
    var totalContacts: Int = 0
) {
    lateinit var contacts: ToMany<Contact>
}

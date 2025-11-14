package com.bulkemailsend.gboxmail360.data

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import io.objectbox.relation.ToOne

@Entity
data class Contact(
    @Id var id: Long = 0,
    var email: String = "",
    var name: String = "",
    var addedAt: Long = System.currentTimeMillis()
) {
    lateinit var contactList: ToOne<ContactList>
}

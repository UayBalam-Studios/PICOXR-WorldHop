package com.uaybalam.globehop.core.trip

/** The two airport fields. The globe always fills the active one (D-13). */
enum class Field {
    FROM,
    TO,
    ;

    val other: Field get() = if (this == FROM) TO else FROM
}

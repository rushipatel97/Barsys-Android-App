package com.app.barsys.models

class OryUserModel {
    var email = ""
    var password = ""
    var firstname = ""
    var lastname = ""
    var dob = ""
    var what_user_looking_to_get_from_barsys = ""
    var select_category = ""

    constructor(
        email: String,
        password: String,
        firstname: String,
        lastname: String,
        dob: String,
        what_user_looking_to_get_from_barsys: String,
        select_category: String
    ) {
        this.email = email
        this.password = password
        this.firstname = firstname
        this.lastname = lastname
        this.dob = dob
        this.what_user_looking_to_get_from_barsys = what_user_looking_to_get_from_barsys
        this.select_category = select_category
    }

    constructor(email: String, password: String) {
        this.email = email
        this.password = password
    }
}
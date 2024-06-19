package com.app.barsys.models


class SearchModel {
    var id = 0
    var searchQuery: String? = null
    var fkUserSessionId = 0
    var addedTime: Long = 0
    var addedDay = 0
    var addedMonth = 0
    var addedYear = 0

    constructor(
        id: Int,
        searchQuery: String?,
        fkUserSessionId: Int,
        addedTime: Long,
        addedDay: Int,
        addedMonth: Int,
        addedYear: Int
    ) {
        this.id = id
        this.searchQuery = searchQuery
        this.fkUserSessionId = fkUserSessionId
        this.addedTime = addedTime
        this.addedDay = addedDay
        this.addedMonth = addedMonth
        this.addedYear = addedYear
    }
}

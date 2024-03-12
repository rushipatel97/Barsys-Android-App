package com.app.barsys.models

class LiquorAndMixerItemModel {
    var title: String? = ""
    var subTitle: String? = ""
    var showHeader: Boolean? = false
    var firstChar: String? = ""
    var qty: Double = 0.0

    constructor(
        title: String?,
        subTitle: String?,
        showHeader: Boolean?,
        firstChar: String?,
        qty: Double = 0.0
    ) {
        this.title = title
        this.subTitle = subTitle
        this.showHeader = showHeader
        this.firstChar = firstChar
        this.qty = qty
    }
}
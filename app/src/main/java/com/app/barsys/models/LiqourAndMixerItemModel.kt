package com.app.barsys.models

class LiqourAndMixerItemModel {
    var title: String? = ""
    var subTitle: String? = ""
    var showHeader: Boolean? = false
    var firstChar: String? = ""

    constructor(title: String?, subTitle: String?, showHeader: Boolean?, firstChar: String?) {
        this.title = title
        this.subTitle = subTitle
        this.showHeader = showHeader
        this.firstChar = firstChar
    }
}
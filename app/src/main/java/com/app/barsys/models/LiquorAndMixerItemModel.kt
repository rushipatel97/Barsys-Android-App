package com.app.barsys.models

import java.io.Serializable

class LiquorAndMixerItemModel : Serializable {

    var title: String? = ""
    var parentTitle: String? = ""
    var subTitle: String? = ""
    var showHeader: Boolean? = false
    var firstChar: String? = ""
    var qty: Double = 0.0
    var id: Int = 0
    var parentId: Int = 0
    var isCustom: Int = 0
    var brandId: Int = 0
    var garnishQuantMetric: String = ""
    var zeroProof: String = "0"

    constructor(
        title: String?,
        subTitle: String?,
        showHeader: Boolean?,
        firstChar: String?,
        qty: Double = 0.0,
        id: Int = 0,
        brandId: Int = 0,
        isCustom: Int = 0,
        garnishQuantMetric: String = "",
        zeroProof: String = "0"
    ) {
        this.title = title
        this.subTitle = subTitle
        this.showHeader = showHeader
        this.firstChar = firstChar
        this.qty = qty
        this.id = id
        this.brandId = brandId
        this.isCustom = isCustom
        this.garnishQuantMetric = garnishQuantMetric
        this.zeroProof = zeroProof
    }

    constructor(
        title: String?,
        subTitle: String?,
        showHeader: Boolean?,
        firstChar: String?,
        qty: Double = 0.0,
        id: Int = 0,
        brandId: Int = 0,
        isCustom: Int = 0,
        garnishQuantMetric: String = "",
        parentTitle: String?,
        parentId: Int = 0,
        zeroProof: String
    ) {
        this.title = title
        this.subTitle = subTitle
        this.showHeader = showHeader
        this.firstChar = firstChar
        this.qty = qty
        this.id = id
        this.brandId = brandId
        this.isCustom = isCustom
        this.garnishQuantMetric = garnishQuantMetric
        this.parentTitle = parentTitle
        this.parentId = parentId
        this.zeroProof = zeroProof
    }

    constructor(
        title: String?,
        qty: Double = 0.0,
        id: Int = 0
    ) {
        this.title = title
        this.qty = qty
        this.id = id
    }
}
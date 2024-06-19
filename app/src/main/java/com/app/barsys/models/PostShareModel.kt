package com.app.barsys.models


class PostShareModel(
    //post_type = 0->blog,1->mixlist,2->recipecurated
    var fkUserId: Int, var fk_post_id: Int, var post_type: String
)


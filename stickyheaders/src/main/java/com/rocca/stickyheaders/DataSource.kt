package com.rocca.stickyheaders

interface DataSource {
    val items: List<StickyHeadersModel>
}

val exampleDataSource = object : DataSource {
    override val items: List<StickyHeadersModel> = List(50) {
        StickyHeadersModel.Item(
            id = it,
            groupId = "- ${(it / 10 * 10)} -",
            content = "$it"
        )
    }.fold(mutableListOf()) { list, item ->
        val id = item.id as Int
        list += item
        if (id > 0 && id % 10 == 9) {
            list += StickyHeadersModel.Header(item.groupId)
        }
        list
    }
}
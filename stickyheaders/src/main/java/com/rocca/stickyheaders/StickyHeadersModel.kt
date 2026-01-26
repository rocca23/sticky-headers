package com.rocca.stickyheaders

sealed class StickyHeadersModel {
    abstract val groupId: String

    data class Item(
        val id: Any,
        override val groupId: String,
        val content: String,
    ) : StickyHeadersModel()

    data class Header(
        override val groupId: String
    ) : StickyHeadersModel()
}
package com.aetherbyte.kaban.data.cloud

enum class CloudCollection(val path: String) {
    CATEGORIES("categories"),
    GOALS("goals"),
    BUDGETS("budgets"),
    TRANSACTIONS("transactions")
}

object CloudPaths {
    fun profile(uid: String): String = "users/$uid/profile/main"
    fun meta(uid: String): String = "users/$uid/meta/sync"
    fun collection(uid: String, collection: CloudCollection): String = "users/$uid/${collection.path}"
    fun document(uid: String, collection: CloudCollection, id: String): String = "users/$uid/${collection.path}/$id"
}

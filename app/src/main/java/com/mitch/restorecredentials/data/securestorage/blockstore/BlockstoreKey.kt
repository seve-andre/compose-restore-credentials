package com.mitch.restorecredentials.data.securestorage.blockstore

sealed class BlockstoreKey(val keyName: String) {
    object AuthToken : BlockstoreKey("auth_token")
}

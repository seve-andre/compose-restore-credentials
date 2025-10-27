package com.mitch.restorecredentials.data.securestorage.blockstore

import android.util.Log
import com.google.android.gms.auth.blockstore.BlockstoreClient
import com.google.android.gms.auth.blockstore.DeleteBytesRequest
import com.google.android.gms.auth.blockstore.RetrieveBytesRequest
import com.google.android.gms.auth.blockstore.StoreBytesData
import com.mitch.restorecredentials.data.securestorage.SecureStorage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

class BlockstoreSecureStorage(
    private val blockstoreClient: BlockstoreClient
) : SecureStorage {

    override suspend fun saveAuthToken(token: String): Boolean {
        return safeSave(BlockstoreKey.AuthToken, token.toByteArray())
    }

    override suspend fun getAuthToken(): String? {
        return safeRetrieve(BlockstoreKey.AuthToken)?.toString(Charsets.UTF_8)
    }

    override suspend fun deleteAuthToken(): Boolean {
        return safeDelete(BlockstoreKey.AuthToken)
    }

    suspend fun safeSave(key: BlockstoreKey, bytes: ByteArray): Boolean {
        return try {
            val isEndToEndAvailable = blockstoreClient.isEndToEndEncryptionAvailable.await()
            val request = createStoreRequest(
                key = key,
                bytes = bytes,
                isEndToEndAvailable = isEndToEndAvailable
            )
            val result = blockstoreClient.storeBytes(request).await()
            Log.d("Blockstore", "Stored bytes with result $result")
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Blockstore", "Failed to store bytes $e")
            false
        }
    }

    suspend fun safeRetrieve(key: BlockstoreKey): ByteArray? {
        return try {
            val result = blockstoreClient.retrieveBytes(createRetrieveRequest(key)).await()
            val bytes = result.blockstoreDataMap[key.keyName]?.bytes ?: return null
            Log.d("Blockstore", "Retrieved bytes with result $result")
            bytes
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Blockstore", "Failed to retrieve bytes $e")
            null
        }
    }

    suspend fun safeDelete(key: BlockstoreKey): Boolean {
        return try {
            val result = blockstoreClient.deleteBytes(createDeleteRequest(key)).await()
            Log.d("Blockstore", "Deleted bytes with result $result")
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Blockstore", "Failed to delete bytes $e")
            false
        }
    }

    fun createStoreRequest(
        key: BlockstoreKey,
        bytes: ByteArray,
        isEndToEndAvailable: Boolean
    ): StoreBytesData {
        return StoreBytesData.Builder()
            .setBytes(bytes)
            .setKey(key.keyName)
            .setShouldBackupToCloud(isEndToEndAvailable)
            .build()
    }

    fun createRetrieveRequest(key: BlockstoreKey): RetrieveBytesRequest {
        return RetrieveBytesRequest.Builder()
            .setKeys(listOf(key.keyName))
            .build()
    }

    fun createDeleteRequest(key: BlockstoreKey): DeleteBytesRequest {
        return DeleteBytesRequest.Builder()
            .setKeys(listOf(key.keyName))
            .build()
    }
}

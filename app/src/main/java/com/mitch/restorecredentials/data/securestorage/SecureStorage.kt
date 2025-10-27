package com.mitch.restorecredentials.data.securestorage

/**
 * Abstraction for securely storing authentication-related data.
 */
interface SecureStorage {

    /**
     * Saves the authentication token securely.
     * @param token The token to store.
     * @return true if saved successfully, false otherwise.
     */
    suspend fun saveAuthToken(token: String): Boolean

    /**
     * Retrieves the stored authentication token, if available.
     * @return The token string or null if not found.
     */
    suspend fun getAuthToken(): String?

    /**
     * Deletes the stored authentication token.
     * @return true if deleted successfully, false otherwise.
     */
    suspend fun deleteAuthToken(): Boolean
}

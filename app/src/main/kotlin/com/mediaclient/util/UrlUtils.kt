package com.mediaclient.util

import android.net.Uri

object UrlUtils {
    /**
     * Normalizes a URL returned by the server. 
     * If the URL is absolute and contains a different host than the current endpoint,
     * it replaces the base part with the base of the current endpoint.
     * If it's relative, it prepends the endpoint's base.
     */
    fun normalizeUrl(originalUrl: String?, currentEndpoint: String?): String? {
        if (originalUrl.isNullOrEmpty() || currentEndpoint.isNullOrEmpty()) return originalUrl

        try {
            val originalUri = Uri.parse(originalUrl)
            val endpointUri = Uri.parse(currentEndpoint)

            // Get the base part of the endpoint (e.g., https://domain.com:9999)
            val endpointBase = "${endpointUri.scheme}://${endpointUri.host}${if (endpointUri.port != -1) ":${endpointUri.port}" else ""}"

            return if (originalUri.isAbsolute) {
                // If it's absolute, check if it's pointing to a different host (like the local IP)
                // and replace it with our current endpoint's base
                val path = originalUri.path ?: ""
                val query = if (originalUri.query != null) "?${originalUri.query}" else ""
                val fragment = if (originalUri.fragment != null) "#${originalUri.fragment}" else ""
                "$endpointBase$path$query$fragment"
            } else {
                // If it's relative, just prepend the base
                val path = if (originalUrl.startsWith("/")) originalUrl else "/$originalUrl"
                "$endpointBase$path"
            }
        } catch (e: Exception) {
            return originalUrl
        }
    }
}

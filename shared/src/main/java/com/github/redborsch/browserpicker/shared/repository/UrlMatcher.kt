package com.github.redborsch.browserpicker.shared.repository

data class UrlMatcher(
    val regex: String,
    val packageName: String,
    val enabled: Boolean = true,
) {

    fun serialize(): String = "${if (enabled) '+' else '-'}$packageName|$regex"

    companion object {

        fun deserialize(value: String): UrlMatcher? {
            if (value.length < 2) return null
            val enabled = when (value[0]) {
                '+' -> true
                '-' -> false
                else -> return null
            }
            val rest = value.substring(1)
            val separatorIndex = rest.indexOf('|')
            if (separatorIndex < 0) return null
            val packageName = rest.substring(0, separatorIndex)
            val regex = rest.substring(separatorIndex + 1)
            if (packageName.isEmpty() || regex.isEmpty()) return null
            return UrlMatcher(regex, packageName, enabled)
        }
    }
}

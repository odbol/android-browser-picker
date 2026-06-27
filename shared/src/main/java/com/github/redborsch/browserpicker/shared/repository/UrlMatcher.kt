package com.github.redborsch.browserpicker.shared.repository

data class UrlMatcher(
    val regex: String,
    val packageName: String,
    val enabled: Boolean = true,
    val stripTracking: Boolean = false,
) {

    fun serialize(): String {
        val base = "${if (enabled) '+' else '-'}$packageName|$regex"
        return if (stripTracking) "$base|T" else base
    }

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
            val afterPkg = rest.substring(separatorIndex + 1)
            val (regex, stripTracking) = if (afterPkg.endsWith("|T")) {
                afterPkg.dropLast(2) to true
            } else {
                afterPkg to false
            }
            if (packageName.isEmpty() || regex.isEmpty()) return null
            return UrlMatcher(regex, packageName, enabled, stripTracking)
        }
    }
}

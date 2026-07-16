package me.ragus.openfing_plus

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
package org.krakos01.count

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
package com.abilash.gotcharacters

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
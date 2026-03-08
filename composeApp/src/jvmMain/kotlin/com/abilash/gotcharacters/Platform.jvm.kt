package com.abilash.gotcharacters

actual fun getPlatform(): Platform = JvmPlatform

private object JvmPlatform : Platform {
    override val name: String = "JVM"
}

package bi.vovota.mib

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
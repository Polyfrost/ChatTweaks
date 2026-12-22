plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
}

polyfrost {
    oneconfig()
    publishing {
        displayName = "{version}"
        versionNumber = "v{version}"
        rawChangelog = true
    }
}

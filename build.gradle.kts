plugins {
    id("org.polyfrost.mod")
}

polyfrost {
    oneconfig()
    publishing {
        displayName = "{version}"
        versionNumber = "v{version}"
        rawChangelog = true
    }
}

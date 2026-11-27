plugins {
    id("commandant.package-ownership")
}

version = providers.environmentVariable("VERSION").orElse("dev").get()

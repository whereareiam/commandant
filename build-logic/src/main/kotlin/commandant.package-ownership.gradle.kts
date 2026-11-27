import me.whereareiam.commandant.buildlogic.PackageOwnershipCheck

// Applied to the root project: `check` fails when two modules of the build ship the same package.
plugins {
    base
}

val shippedJars = configurations.create("shippedJars") {
    isCanBeConsumed = false
    isCanBeResolved = true
    isTransitive = false
}

subprojects.forEach { module ->
    dependencies.add(shippedJars.name, dependencies.project(mapOf("path" to module.path)))
}

val checkPackageOwnership = tasks.register<PackageOwnershipCheck>("checkPackageOwnership") {
    description = "Fails when two modules of the build ship the same package."
    group = LifecycleBasePlugin.VERIFICATION_GROUP
    jars.from(shippedJars)
    report.set(layout.buildDirectory.file("reports/package-ownership.txt"))
}

tasks.named("check") {
    dependsOn(checkPackageOwnership)
}

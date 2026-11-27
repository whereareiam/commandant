package me.whereareiam.commandant.buildlogic

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.util.zip.ZipFile

/**
 * Fails when two jars of the build ship classes of the same package.
 *
 * Each jar must load as a Java module of its own (NeoForge loads every library as one), and the module
 * system refuses two modules that share a package.
 */
abstract class PackageOwnershipCheck : DefaultTask() {
    /** The jars the build publishes. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val jars: ConfigurableFileCollection

    /** The packages each jar ships, written when no package is shared. */
    @get:OutputFile
    abstract val report: RegularFileProperty

    @TaskAction
    fun check() {
        val owners = sortedMapOf<String, MutableSet<String>>()
        jars.files.sortedBy { it.name }.forEach { jar ->
            ZipFile(jar).use { zip ->
                zip.entries().asSequence()
                    .map { it.name }
                    .filter { it.endsWith(".class") && it != "module-info.class" && !it.startsWith("META-INF/") }
                    .map { it.substringBeforeLast('/', "").replace('/', '.') }
                    .forEach { owners.getOrPut(it) { sortedSetOf() }.add(jar.name) }
            }
        }

        val shared = owners.filterValues { it.size > 1 }
        if (shared.isNotEmpty()) {
            val lines = shared.entries.joinToString("\n") { (pkg, jarNames) -> "  $pkg: ${jarNames.joinToString(", ")}" }
            throw GradleException("Packages shipped by more than one jar; each package needs one owning module:\n$lines")
        }

        report.get().asFile.writeText(owners.entries.joinToString("\n", postfix = "\n") { (pkg, jarNames) -> "$pkg ${jarNames.single()}" })
    }
}

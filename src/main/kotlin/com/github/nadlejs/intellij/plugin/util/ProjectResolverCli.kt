package com.github.nadlejs.intellij.plugin.util

import java.nio.file.Files
import java.nio.file.Path

object ProjectResolverCli {

	private val ENTRY_POINTS = listOf("lib/cli.js", "cli.mjs")

	/** Released packages ship lib/cli.js; old pkg.pr.new snapshots shipped cli.mjs. */
	fun find(nodeModules: Path): String? {
		findIn(nodeModules)?.let { return it }

		val nadleLink = nodeModules.resolve("nadle")
		if (!Files.exists(nadleLink)) return null
		return findIn(nadleLink.toRealPath().parent)
	}

	private fun findIn(modulesDir: Path): String? {
		val packageDir = modulesDir.resolve("@nadle/project-resolver")
		return ENTRY_POINTS.map { packageDir.resolve(it) }
			.firstOrNull { Files.exists(it) }
			?.toString()
	}
}

package com.github.nadlejs.intellij.plugin.util

import java.nio.file.Files
import java.nio.file.Path
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ProjectResolverCliTest {

	@get:Rule
	val tmp = TemporaryFolder()

	private fun touch(path: Path): Path {
		Files.createDirectories(path.parent)
		return Files.createFile(path)
	}

	@Test
	fun `finds lib cli js of a released package`() {
		val nodeModules = tmp.root.toPath().resolve("node_modules")
		val cli = touch(nodeModules.resolve("@nadle/project-resolver/lib/cli.js"))
		assertEquals(cli.toString(), ProjectResolverCli.find(nodeModules))
	}

	@Test
	fun `falls back to cli mjs of a snapshot`() {
		val nodeModules = tmp.root.toPath().resolve("node_modules")
		val cli = touch(nodeModules.resolve("@nadle/project-resolver/cli.mjs"))
		assertEquals(cli.toString(), ProjectResolverCli.find(nodeModules))
	}

	@Test
	fun `prefers lib cli js over cli mjs`() {
		val nodeModules = tmp.root.toPath().resolve("node_modules")
		touch(nodeModules.resolve("@nadle/project-resolver/cli.mjs"))
		val cli = touch(nodeModules.resolve("@nadle/project-resolver/lib/cli.js"))
		assertEquals(cli.toString(), ProjectResolverCli.find(nodeModules))
	}

	@Test
	fun `finds package beside the real path of nadle`() {
		val store = tmp.newFolder("store").toPath()
		val cli = touch(store.resolve("@nadle/project-resolver/lib/cli.js"))
		Files.createDirectories(store.resolve("nadle"))
		val nodeModules = tmp.newFolder("project", "node_modules").toPath()
		Files.createSymbolicLink(nodeModules.resolve("nadle"), store.resolve("nadle"))
		val found = Path.of(ProjectResolverCli.find(nodeModules)!!)
		assertEquals(cli.toRealPath(), found.toRealPath())
	}

	@Test
	fun `returns null when missing`() {
		assertNull(ProjectResolverCli.find(tmp.root.toPath().resolve("node_modules")))
	}
}

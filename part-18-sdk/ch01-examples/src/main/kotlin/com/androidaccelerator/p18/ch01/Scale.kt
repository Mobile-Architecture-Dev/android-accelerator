package com.androidaccelerator.p18.ch01

import com.android.tools.r8.CompilationMode
import com.android.tools.r8.D8
import com.android.tools.r8.D8Command
import com.android.tools.r8.Diagnostic
import com.android.tools.r8.DiagnosticsHandler
import com.android.tools.r8.JdkClassFileProvider
import com.android.tools.r8.OutputMode
import com.android.tools.r8.R8
import com.android.tools.r8.R8Command
import com.android.tools.r8.origin.Origin
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.extension
import kotlin.io.path.readBytes
import kotlin.streams.asSequence

data class Weight(val files: Int, val jarBytes: Long, val dexBytes: Long, val methodReferences: Int)

/** Weighs libraries with the tools that build an APK: D8 without shrinking, and R8 with it. */
object Scale {
    private const val MIN_API = 26

    /** Everything that the library brings along, as if nothing were ever removed. */
    fun whole(jars: List<Path>): Weight {
        val out = Files.createTempDirectory("dex")
        D8.run(
            D8Command.builder(Quiet).addProgramFiles(jars).addLibraryResourceProvider(JdkClassFileProvider.fromSystemJdk())
                .setMinApiLevel(MIN_API).setMode(CompilationMode.RELEASE).setOutput(out, OutputMode.DexIndexed).build(),
        )
        return weigh(jars, out)
    }

    /** What's left of it in an app that calls [entry]. The rules inside the JARs are applied, as in a real build. */
    fun used(jars: List<Path>, appClasses: List<Path>, entry: String): Weight {
        val out = Files.createTempDirectory("dex")
        val rules = listOf("-keep class $entry { public static java.lang.String run(); }", "-dontwarn **")
        R8.run(
            R8Command.builder(Quiet).addProgramFiles(jars + appClasses).addLibraryResourceProvider(JdkClassFileProvider.fromSystemJdk())
                .addProguardConfiguration(rules, Origin.unknown()).enableLegacyFullModeForKeepRules(false)
                .setMinApiLevel(MIN_API).setMode(CompilationMode.RELEASE).setOutput(out, OutputMode.DexIndexed).build(),
        )
        return weigh(jars, out)
    }

    private object Quiet : DiagnosticsHandler {
        override fun info(info: Diagnostic) = Unit
        override fun warning(warning: Diagnostic) = Unit
    }

    private fun weigh(jars: List<Path>, out: Path): Weight {
        val dex = Files.list(out).use { all -> all.asSequence().filter { it.extension == "dex" }.map { it.readBytes() }.toList() }
        return Weight(jars.size, jars.sumOf { Files.size(it) }, dex.sumOf { it.size.toLong() }, dex.sumOf(::methodReferences))
    }

    /** The header of a DEX file says how many methods it mentions. This is the number with the limit of 65,536. */
    private fun methodReferences(dex: ByteArray) = ByteBuffer.wrap(dex).order(ByteOrder.LITTLE_ENDIAN).getInt(0x58)
}

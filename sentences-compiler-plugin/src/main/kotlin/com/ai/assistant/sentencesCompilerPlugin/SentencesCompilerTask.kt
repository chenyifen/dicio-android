package com.ai.assistant.sentencesCompilerPlugin

import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction
import com.ai.assistant.sentencesCompilerPlugin.data.ParsedData
import com.ai.assistant.sentencesCompilerPlugin.data.checkSentences
import com.ai.assistant.sentencesCompilerPlugin.data.extractDataFromFiles
import com.ai.assistant.sentencesCompilerPlugin.data.parseSentences
import com.ai.assistant.sentencesCompilerPlugin.gen.generateSkillSentencesKt
import com.ai.assistant.sentencesCompilerPlugin.util.SentencesCompilerPluginException

open class SentencesCompilerTask : DefaultTask() {
    @InputDirectory
    val inputDir: DirectoryProperty = project.objects.directoryProperty().apply {
        set(project.file("src/main/sentences"))
    }

    @OutputDirectory
    val outputDir: DirectoryProperty = project.objects.directoryProperty().apply {
        set(project.layout.buildDirectory.dir("generated/sentences_compiler_plugin"))
    }

    @Throws(SentencesCompilerPluginException::class)
    @TaskAction
    fun generateResource() {
        val inputDirFile = inputDir.get().asFile
        val outputDirFile = outputDir.get().asFile

        val rawData = extractDataFromFiles(logger, inputDirFile)
        val parsedData = ParsedData(
            skills = rawData.skills.map(::parseSentences),
            languages = rawData.languages
        )
        parsedData.skills.forEach(::checkSentences)

        generateSkillSentencesKt(parsedData, outputDirFile)
    }
}

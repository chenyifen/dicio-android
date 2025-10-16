package com.ai.assistant.skills.listening

import org.dicio.skill.context.SkillContext
import com.ai.assistant.R
import com.ai.assistant.io.graphical.HeadlineSpeechSkillOutput
import com.ai.assistant.util.getString

class ListeningOutput(
    private val isWakeWordEnabled: Boolean,
    private val previouslyRunning: Boolean,
    private val shouldBeRunning: Boolean,
) : HeadlineSpeechSkillOutput {
    override fun getSpeechOutput(ctx: SkillContext): String = if (!isWakeWordEnabled) {
        ctx.getString(R.string.skill_listening_disabled)
    } else if (previouslyRunning) {
        if (shouldBeRunning) {
            ctx.getString(R.string.skill_listening_already_listening)
        } else {
            ctx.getString(R.string.skill_listening_stop_listening)
        }
    } else {
        if (shouldBeRunning) {
            ctx.getString(R.string.skill_listening_started_listening)
        } else {
            ctx.getString(R.string.skill_listening_not_listening)
        }
    }
}

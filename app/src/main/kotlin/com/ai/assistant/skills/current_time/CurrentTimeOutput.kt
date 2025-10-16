package com.ai.assistant.skills.current_time

import org.dicio.skill.context.SkillContext
import com.ai.assistant.R
import com.ai.assistant.io.graphical.HeadlineSpeechSkillOutput
import com.ai.assistant.util.getString

class CurrentTimeOutput(
    private val timeStr: String,
) : HeadlineSpeechSkillOutput {
    override fun getSpeechOutput(ctx: SkillContext): String =
        ctx.getString(R.string.skill_time_current_time, timeStr)
}

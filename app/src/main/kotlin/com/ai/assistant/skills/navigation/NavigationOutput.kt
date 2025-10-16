package com.ai.assistant.skills.navigation

import org.dicio.skill.context.SkillContext
import com.ai.assistant.R
import com.ai.assistant.io.graphical.HeadlineSpeechSkillOutput
import com.ai.assistant.util.getString

class NavigationOutput(
    private val where: String?,
) : HeadlineSpeechSkillOutput {
    override fun getSpeechOutput(ctx: SkillContext): String = if (where.isNullOrBlank()) {
        ctx.getString(R.string.skill_navigation_specify_where)
    } else {
        ctx.getString(R.string.skill_navigation_navigating_to, where)
    }
}

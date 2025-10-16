package com.ai.assistant.skills.listening

import kotlinx.coroutines.flow.first
import org.dicio.skill.context.SkillContext
import org.dicio.skill.skill.SkillOutput
import org.dicio.skill.standard.StandardRecognizerData
import org.dicio.skill.standard.StandardRecognizerSkill
import com.ai.assistant.io.wake.WakeService
import com.ai.assistant.sentences.Sentences.Listening
import com.ai.assistant.settings.datastore.WakeDevice

class ListeningSkill(val listeningInfo: ListeningInfo, data: StandardRecognizerData<Listening>) :
    StandardRecognizerSkill<Listening>(listeningInfo, data) {

    override suspend fun generateOutput(ctx: SkillContext, inputData: Listening): SkillOutput {
        if (listeningInfo.dataStore.data.first().wakeDevice == WakeDevice.WAKE_DEVICE_NOTHING) {
            return ListeningOutput(false, false, false)
        }

        val previouslyRunning = WakeService.isRunning()
        val shouldBeRunning = when (inputData) {
            is Listening.Start -> true
            is Listening.Stop -> false
        }
        if (shouldBeRunning) {
            WakeService.start(ctx.android)
        } else {
            WakeService.stop(ctx.android)
        }
        return ListeningOutput(true, previouslyRunning, shouldBeRunning)
    }
}

package com.ai.assistant.screenshot

import kotlinx.coroutines.flow.MutableStateFlow
import com.ai.assistant.di.SttInputDeviceWrapper
import com.ai.assistant.io.input.InputEvent
import com.ai.assistant.io.input.SttState

class FakeSttInputDeviceWrapper : SttInputDeviceWrapper {
    override val uiState: MutableStateFlow<SttState> = MutableStateFlow(SttState.NotInitialized)

    override fun tryLoad(thenStartListeningEventListener: ((InputEvent) -> Unit)?): Boolean {
        return true
    }

    override fun stopListening() {
    }

    override fun onClick(eventListener: (InputEvent) -> Unit) {
    }

    override fun reinitializeToReleaseResources() {
    }
}

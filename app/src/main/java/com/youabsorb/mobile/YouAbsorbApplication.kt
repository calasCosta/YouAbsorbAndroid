package com.youabsorb.mobile

import android.app.Application
import androidx.compose.runtime.toMutableStateList
import com.youabsorb.mobile.data.InMemoryLearningRepository
import com.youabsorb.mobile.domain.LearningRepository
import com.youabsorb.mobile.network.BackendGateway
import com.youabsorb.mobile.network.UnconfiguredBackendGateway
import com.youabsorb.mobile.state.YouAbsorbViewModel

/** Manual composition root: easy to replace with Hilt after APIs are defined. */
class AppContainer {
    val learningRepository: LearningRepository = InMemoryLearningRepository()
    private val words = learningRepository.loadWords().toMutableStateList()

    fun createViewModel() = YouAbsorbViewModel(learningRepository, words)

    val backendGateway: BackendGateway = UnconfiguredBackendGateway()
}

class YouAbsorbApplication : Application() {
    val container: AppContainer by lazy { AppContainer() }

}

package com.example.appinduztek.testutil

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * Cambia Dispatchers.Main (que en la JVM de los tests no existe) por un
 * dispatcher de prueba.
 *
 * Sin esto, viewModelScope.launch falla con
 * "Module with the Main dispatcher had failed to initialize".
 * Al usar StandardTestDispatcher las corrutinas quedan en cola hasta que el
 * test llama a advanceUntilIdle(): asi se revisan los resultados sin esperas.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val dispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {

    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

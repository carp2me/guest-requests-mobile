package ru.nto.guestmanagement.mobile.ui.refresh

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Защита от повторных обновлений: пока запущенное через [launch] обновление выполняется, новый запуск игнорируется
 * (возвращает `null`), второй запрос не создаётся. [cancel] прерывает текущее обновление (например, при смене фильтра).
 * Реализовать. Сигнатуры фиксированы: ими пользуются ViewModel списка и деталей.
 */
class RefreshGate {
    private var currentJob: Job ?= null
    fun launch(scope: CoroutineScope, block: suspend () -> Unit): Job? {
        if (currentJob?.isActive ?: false){
            return null
        }
        val job = scope.launch {
            try {
                block()
            }
            finally {
                currentJob = null
            }
        }
        currentJob = job
        return job
    }

    fun cancel() {
        currentJob?.cancel()
        currentJob = null
    }
}

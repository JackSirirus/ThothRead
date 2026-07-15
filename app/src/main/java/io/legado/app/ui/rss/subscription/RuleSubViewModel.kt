package io.legado.app.ui.rss.subscription

import android.app.Application
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.legado.app.base.BaseViewModel
import io.legado.app.data.entities.RuleSub
import io.legado.app.data.repository.RuleSubRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class RuleSubViewModel @Inject constructor(
    application: Application,
    private val ruleSubRepository: RuleSubRepository
) : BaseViewModel(application) {

    val all: List<RuleSub> get() = ruleSubRepository.all

    fun flowAll(): Flow<List<RuleSub>> = ruleSubRepository.flowAll()

    val maxOrder: Int get() = ruleSubRepository.maxOrder

    fun findByUrl(url: String): RuleSub? = ruleSubRepository.findByUrl(url)

    fun insert(vararg ruleSub: RuleSub) {
        execute(scope = viewModelScope) { ruleSubRepository.insert(*ruleSub) }
    }

    fun delete(vararg ruleSub: RuleSub) {
        execute(scope = viewModelScope) { ruleSubRepository.delete(*ruleSub) }
    }

    fun update(vararg ruleSub: RuleSub) {
        execute(scope = viewModelScope) { ruleSubRepository.update(*ruleSub) }
    }

    fun upOrder() {
        execute(scope = viewModelScope) {
            val sourceSubs = ruleSubRepository.all
            for ((index: Int, ruleSub: RuleSub) in sourceSubs.withIndex()) {
                ruleSub.customOrder = index + 1
            }
            ruleSubRepository.update(*sourceSubs.toTypedArray())
        }
    }
}

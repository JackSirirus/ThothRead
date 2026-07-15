package io.legado.app.data.repository.impl

import io.legado.app.data.dao.RuleSubDao
import io.legado.app.data.entities.RuleSub
import io.legado.app.data.repository.RuleSubRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RuleSubRepositoryImpl @Inject constructor(
    private val ruleSubDao: RuleSubDao
) : RuleSubRepository {

    override val all: List<RuleSub> get() = ruleSubDao.all

    override fun flowAll(): Flow<List<RuleSub>> = ruleSubDao.flowAll()

    override val maxOrder: Int get() = ruleSubDao.maxOrder

    override fun findByUrl(url: String): RuleSub? = ruleSubDao.findByUrl(url)

    override fun insert(vararg ruleSub: RuleSub) = ruleSubDao.insert(*ruleSub)

    override fun delete(vararg ruleSub: RuleSub) = ruleSubDao.delete(*ruleSub)

    override fun update(vararg ruleSub: RuleSub) = ruleSubDao.update(*ruleSub)
}

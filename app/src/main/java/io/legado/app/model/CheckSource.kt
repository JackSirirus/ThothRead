package io.legado.app.model

import android.content.Context
import io.legado.app.R
import io.legado.app.constant.IntentAction
import io.legado.app.data.entities.BookSourcePart
import io.legado.app.help.CacheManager
import io.legado.app.help.IntentData
import io.legado.app.service.CheckSourceService
import io.legado.app.utils.startService
import splitties.init.appCtx

object CheckSource {
    var keyword = "我的"

    //校验设置 — 惰性初始化，避免对象加载时触发 appDb/appCtx 依赖链
    private var _timeout: Long? = null
    var timeout: Long
        get() = _timeout ?: (CacheManager.getLong("checkSourceTimeout") ?: 180000L)
            .also { _timeout = it }
        set(value) { _timeout = value }

    private var _wSourceComment: Boolean? = null
    var wSourceComment: Boolean
        get() = _wSourceComment ?: (CacheManager.get("wSourceComment")?.toBoolean() ?: true)
            .also { _wSourceComment = it }
        set(value) { _wSourceComment = value }

    private var _checkDomain: Boolean? = null
    var checkDomain: Boolean
        get() = _checkDomain ?: (CacheManager.get("checkDomain")?.toBoolean() ?: false)
            .also { _checkDomain = it }
        set(value) { _checkDomain = value }

    private var _checkSearch: Boolean? = null
    var checkSearch: Boolean
        get() = _checkSearch ?: (CacheManager.get("checkSearch")?.toBoolean() ?: true)
            .also { _checkSearch = it }
        set(value) { _checkSearch = value }

    private var _checkDiscovery: Boolean? = null
    var checkDiscovery: Boolean
        get() = _checkDiscovery ?: (CacheManager.get("checkDiscovery")?.toBoolean() ?: true)
            .also { _checkDiscovery = it }
        set(value) { _checkDiscovery = value }

    private var _checkInfo: Boolean? = null
    var checkInfo: Boolean
        get() = _checkInfo ?: (CacheManager.get("checkInfo")?.toBoolean() ?: true)
            .also { _checkInfo = it }
        set(value) { _checkInfo = value }

    private var _checkCategory: Boolean? = null
    var checkCategory: Boolean
        get() = _checkCategory ?: (CacheManager.get("checkCategory")?.toBoolean() ?: true)
            .also { _checkCategory = it }
        set(value) { _checkCategory = value }

    private var _checkContent: Boolean? = null
    var checkContent: Boolean
        get() = _checkContent ?: (CacheManager.get("checkContent")?.toBoolean() ?: true)
            .also { _checkContent = it }
        set(value) { _checkContent = value }

    private var _deleteFailed: Boolean? = null
    var deleteFailed: Boolean
        get() = _deleteFailed ?: (CacheManager.get("deleteFailed")?.toBoolean() ?: false)
            .also { _deleteFailed = it }
        set(value) { _deleteFailed = value }
    val summary get() = upSummary()

    fun start(context: Context, sources: List<BookSourcePart>) {
        val selectedIds = sources.map {
            it.bookSourceUrl
        }
        IntentData.put("checkSourceSelectedIds", selectedIds)
        context.startService<CheckSourceService> {
            action = IntentAction.start
        }
    }

    fun stop(context: Context) {
        context.startService<CheckSourceService> {
            action = IntentAction.stop
        }
    }

    fun resume(context: Context) {
        context.startService<CheckSourceService> {
            action = IntentAction.resume
        }
    }

    fun putConfig() {
        CacheManager.put("checkSourceTimeout", timeout)
        CacheManager.put("wSourceComment", wSourceComment)
        CacheManager.put("checkDomain", checkDomain)
        CacheManager.put("checkSearch", checkSearch)
        CacheManager.put("checkDiscovery", checkDiscovery)
        CacheManager.put("checkInfo", checkInfo)
        CacheManager.put("checkCategory", checkCategory)
        CacheManager.put("checkContent", checkContent)
        CacheManager.put("deleteFailed", deleteFailed)
    }

    private fun upSummary(): String {
        var checkItem = ""
        if (checkDomain) checkItem = "$checkItem ${appCtx.getString(R.string.domain)}"
        if (checkSearch) checkItem = "$checkItem ${appCtx.getString(R.string.search)}"
        if (checkDiscovery) checkItem = "$checkItem ${appCtx.getString(R.string.discovery)}"
        if (checkInfo) checkItem = "$checkItem ${appCtx.getString(R.string.source_tab_info)}"
        if (checkCategory) checkItem = "$checkItem ${appCtx.getString(R.string.chapter_list)}"
        if (checkContent) checkItem = "$checkItem ${appCtx.getString(R.string.main_body)}"
        return appCtx.getString(
            R.string.check_source_config_summary,
            (timeout / 1000).toString(),
            checkItem
        )
    }
}
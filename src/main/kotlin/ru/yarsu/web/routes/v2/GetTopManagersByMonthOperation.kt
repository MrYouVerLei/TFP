package ru.yarsu.web.routes.v2

import ru.yarsu.SwgStorage
import ru.yarsu.groupByAndTransform
import java.time.YearMonth
import java.util.UUID


interface GetTopManagersByMonthOperation {
    fun get(
        month: YearMonth
    ): List<Pair<UUID, Int>>
}

class GetTopManagersByMonthOperationImpl(
    private val storage: SwgStorage,
) : GetTopManagersByMonthOperation {
    override fun get(
        month: YearMonth
    ): List<Pair<UUID, Int>> {
        val shipmentsActs = storage.getSwgList()
        val filterMonthActs = shipmentsActs.filter { YearMonth.from(it.shipmentDateTime) == month }
        val managerActCounts  = filterMonthActs.groupByAndTransform(
            keySelector = { it.manager },
            transform = { manager, acts -> manager to acts.size }
        )
        val sortedManagers = managerActCounts.sortedByDescending { it.second }

        return sortedManagers.take(3)
    }
}
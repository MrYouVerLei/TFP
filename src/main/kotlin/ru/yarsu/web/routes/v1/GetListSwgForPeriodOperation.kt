package ru.yarsu.web.routes.v1

import ru.yarsu.Swg
import ru.yarsu.SwgStorage
import ru.yarsu.web.routes.calculatePagination
import ru.yarsu.web.routes.queryShipments
import java.time.LocalDate

interface GetListSwgForPeriodOperation {
    fun get(
        from: LocalDate,
        to: LocalDate,
        page: Int,
        recordsPerPage: Int,
    ): List<Swg>
}

class GetListSwgForPeriodOperationImpl(
    private val storage: SwgStorage,
) : GetListSwgForPeriodOperation {
    override fun get(
        from: LocalDate,
        to: LocalDate,
        page: Int,
        recordsPerPage: Int,
    ): List<Swg> {
        val shipmentsActs = queryShipments(storage.getSwgList()) {
            it.shipmentDateTime.toLocalDate() in from..to
        }
        val shipmentsActsPagination = calculatePagination(shipmentsActs, page, recordsPerPage)

        return shipmentsActsPagination
    }
}

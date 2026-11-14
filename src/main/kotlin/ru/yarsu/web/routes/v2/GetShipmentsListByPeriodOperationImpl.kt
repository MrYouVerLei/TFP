package ru.yarsu.web.routes.v2

import ru.yarsu.Swg
import ru.yarsu.SwgStorage
import ru.yarsu.web.routes.calculatePagination
import ru.yarsu.web.routes.queryShipments
import java.time.LocalDate

interface GetShipmentsListByPeriodOperation {
    fun get(
        from: LocalDate,
        to: LocalDate,
        pagParam: PaginationParameters,
    ): List<Swg>
}

class GetShipmentsListByPeriodOperationImpl(
    private val storage: SwgStorage,
) : GetShipmentsListByPeriodOperation {
    override fun get(
        from: LocalDate,
        to: LocalDate,
        pagParam: PaginationParameters,
    ): List<Swg> {
        val page = pagParam.page
        val recordsPerPage = pagParam.recordsPerPage
        val shipmentsActs = queryShipments(storage.getSwgList()) {
            it.shipmentDateTime.toLocalDate() in from..to
        }
        val shipmentsActsPagination = calculatePagination(shipmentsActs, page, recordsPerPage)

        return shipmentsActsPagination
    }
}

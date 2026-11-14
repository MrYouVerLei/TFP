package ru.yarsu.web.routes.v2

import ru.yarsu.Swg
import ru.yarsu.SwgStorage
import ru.yarsu.TypeSwg
import ru.yarsu.web.routes.calculatePagination
import ru.yarsu.web.routes.queryShipments

interface GetShipmentsListByTypeOperation {
    fun get(
        type: TypeSwg,
        pagParam: PaginationParameters,
    ): List<Swg>
}

class GetShipmentsListByTypeOperationImpl(
    private val storage: SwgStorage,
) : GetShipmentsListByTypeOperation {
    override fun get(
        type: TypeSwg,
        pagParam: PaginationParameters,
    ) : List<Swg> {
        val page = pagParam.page
        val recordsPerPage = pagParam.recordsPerPage
        val shipmentsActs = queryShipments(storage.getSwgList(), compareByDescending<Swg> { it.shipmentDateTime }.thenBy { it.id }) {
            it.swg == type
        }
        val shipmentsActsPagination = calculatePagination(shipmentsActs, page, recordsPerPage)

        return shipmentsActsPagination
    }
}

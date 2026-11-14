package ru.yarsu.web.routes.v2

import ru.yarsu.Swg
import ru.yarsu.SwgStorage
import ru.yarsu.web.routes.calculatePagination
import ru.yarsu.web.routes.queryShipments

interface GetShipmentsListOperation {
    fun get(pagParam: PaginationParameters): List<Swg>
}

class GetShipmentsListOperationImpl(
    private val storage: SwgStorage,
) : GetShipmentsListOperation {
    override fun get(pagParam: PaginationParameters): List<Swg> {
        val page = pagParam.page
        val recordsPerPage = pagParam.recordsPerPage
        val swgSort = queryShipments(storage.getSwgList());
        val shipmentsActsPagination = calculatePagination(swgSort, page, recordsPerPage)

        return shipmentsActsPagination
    }
}

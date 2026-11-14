package ru.yarsu.web.routes.v1

import ru.yarsu.Swg
import ru.yarsu.SwgStorage
import ru.yarsu.web.routes.calculatePagination
import ru.yarsu.web.routes.queryShipments

interface GetListSwgOperation {
    fun get(
        page: Int,
        recordsPerPage: Int,
    ): List<Swg>
}

class GetListSwgOperationImpl(
    private val storage: SwgStorage,
) : GetListSwgOperation {
    override fun get(
        page: Int,
        recordsPerPage: Int,
    ): List<Swg> {
        val swgSort = queryShipments(storage.getSwgList());
        val shipmentsActsPagination = calculatePagination(swgSort, page, recordsPerPage)

        return shipmentsActsPagination
    }
}

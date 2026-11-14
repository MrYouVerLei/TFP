package ru.yarsu.web.routes.v1

import ru.yarsu.Swg
import ru.yarsu.SwgStorage
import ru.yarsu.TypeSwg
import ru.yarsu.web.routes.calculatePagination
import ru.yarsu.web.routes.queryShipments

interface GetListSwgByTypeOperation {
    fun get(
        type: TypeSwg,
        page: Int,
        recordsPerPage: Int,
    ): List<Swg>
}

class GetListSwgByTypeOperationImpl(
    private val storage: SwgStorage,
) : GetListSwgByTypeOperation {
    override fun get(
        type: TypeSwg,
        page: Int,
        recordsPerPage: Int,
    ): List<Swg> {
        val shipmentsActs = queryShipments(storage.getSwgList(), compareByDescending<Swg> { it.shipmentDateTime }.thenBy { it.id }) {
            it.swg == type
        }
        val shipmentsActsPagination = calculatePagination(shipmentsActs, page, recordsPerPage)

        return shipmentsActsPagination
    }
}

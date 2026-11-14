package ru.yarsu.web.routes.v1

import ru.yarsu.Swg
import ru.yarsu.SwgStorage
import ru.yarsu.web.routes.queryShipments

interface GetListSwgForYearOperation {
    fun get(year: Int): List<Swg>
}

class GetListSwgForYearOperationImpl(
    private val storage: SwgStorage,
) : GetListSwgForYearOperation {
    override fun get(year: Int): List<Swg> = queryShipments(storage.getSwgList()) {
        it.shipmentDateTime.year == year
    }
}

package ru.yarsu.web.routes.v2

import ru.yarsu.Swg
import ru.yarsu.SwgStorage
import ru.yarsu.web.routes.queryShipments
import java.util.UUID

interface GetShipmentsListByTruckIdOperation {
    fun get(id: UUID): List<Swg>
}

class GetShipmentsListByTruckIdOperationImpl(
    private val storage: SwgStorage,
) : GetShipmentsListByTruckIdOperation {
    override fun get(id: UUID): List<Swg> {
        val shipmentsActs = queryShipments(storage.getSwgList(), compareByDescending<Swg> { it.shipmentDateTime }.thenByDescending { it.id }) {
            it.dumpTruck == id
        }
        return shipmentsActs
    }
}

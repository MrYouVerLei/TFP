package ru.yarsu.web.routes.v2

import ru.yarsu.DumpTruck
import ru.yarsu.SwgStorage
import ru.yarsu.web.routes.calculateShipmentsCountForTrucks

interface GetTrucksListWithShipmentsCountOperation {
    fun get(trucksList: List<DumpTruck>): Map<DumpTruck, Int>
}

class GetTrucksListWithShipmentsCountOperationImpl(
    private val swgStorage: SwgStorage,
) : GetTrucksListWithShipmentsCountOperation {
    override fun get(trucksList: List<DumpTruck>): Map<DumpTruck, Int> {
        return calculateShipmentsCountForTrucks(trucksList, swgStorage.getSwgList())
    }
}

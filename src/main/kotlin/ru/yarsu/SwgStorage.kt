package ru.yarsu

import ru.yarsu.web.routes.v2.EditShipment
import ru.yarsu.web.routes.v2.NewShipment
import ru.yarsu.web.routes.v2.updateSwgFields
import java.util.UUID

class SwgStorage(
    swgList: List<Swg>,
) {
    // A
    private var swgMap = mapOf<UUID, Swg>()

    // A
    init {
        swgMap = swgList.associateBy { it.id }
    }

    // A
    fun getSwgList(): List<Swg> = swgMap.values.toList()

    // A
    fun get(id: UUID): Swg? = swgMap[id]

    // A
    fun add(newShipment: NewShipment, uuid: UUID): UUID {
        val swg = Swg(
            uuid,
            newShipment.title,
            newShipment.swg,
            newShipment.measure,
            newShipment.count,
            newShipment.price,
            newShipment.cost,
            newShipment.shipmentDateTime,
            newShipment.dumpTruck,
            newShipment.washing,
            newShipment.manager,
        )
        val newMap = putShipment(swgMap, swg)
        swgMap = newMap;

        return swg.id
    }

    // C
    private fun putShipment(map: Map<UUID, Swg>, shipment: Swg): Map<UUID, Swg> {
        val newMap = map.toMutableMap()
        newMap[shipment.id] = shipment
        return newMap
    }

    // A
    fun update(shipment: Swg, editShipment: EditShipment) {
        val editSwg = shipment.updateSwgFields(editShipment)
        val newMap = putShipment(swgMap, editSwg)
        swgMap = newMap;

        return
    }
}

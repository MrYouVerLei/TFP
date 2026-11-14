package ru.yarsu.web.routes.v2

import ru.yarsu.Swg
import ru.yarsu.SwgStorage
import ru.yarsu.web.routes.generateId
import java.util.UUID

interface CreateNewShipmentOperation {
    fun create(newShipment: NewShipment): UUID
}

class CreateNewShipmentOperationImpl(
    private val storage: SwgStorage,
) : CreateNewShipmentOperation {
    override fun create(newShipment: NewShipment): UUID {
        val uuid = generateId(storage.getSwgList().map { it.id })
        return storage.add(newShipment, uuid)
    }
}

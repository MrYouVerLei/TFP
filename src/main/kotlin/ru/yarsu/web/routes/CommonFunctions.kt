package ru.yarsu.web.routes

import ru.yarsu.DumpTruck
import ru.yarsu.Swg
import java.util.*
import kotlin.Comparator

// C
fun queryShipments(
    shipments: Collection<Swg>,
    comparator: Comparator<Swg> = compareBy<Swg> { it.shipmentDateTime }.thenBy { it.id },
    predicate: (Swg) -> Boolean = { true },
): List<Swg> {
    val filtered = shipments.filter(predicate)
    val sorted = filtered.sortedWith(comparator)

    return sorted
}

// C
fun <T> calculatePagination(list: List<T>, page: Int, recordsPerPage: Int,): List<T> {
    val startIndex = recordsPerPage * (page - 1)
    if (startIndex > list.size) {
        return listOf()
    }
    var lastIndex = recordsPerPage * page
    if (lastIndex > list.size) {
        lastIndex = list.size
    }

    return list.subList(startIndex, lastIndex).toList()
}

// A
fun generateId(ids: List<UUID>): UUID {
    var uuid = UUID.randomUUID()
    while (ids.contains(uuid)) {
        uuid = UUID.randomUUID()
    }

    return uuid
}

// C
fun reformatListToCsv(list: Collection<Swg>): List<List<String>> =
    list.map { it.toStringInCsvFile() }

// C
fun calculateShipmentsCountForTrucks(trucksList: List<DumpTruck>, shipments: Collection<Swg>): Map<DumpTruck, Int> {
    val resultMap = mutableMapOf<DumpTruck, Int>()
    for (item in trucksList) {
        resultMap[item] = shipments.count { it.dumpTruck == item.id }
    }
    return resultMap
}
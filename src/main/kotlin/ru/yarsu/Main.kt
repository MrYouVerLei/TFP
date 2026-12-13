package ru.yarsu

import com.beust.jcommander.JCommander
import com.github.doyaaaaaken.kotlincsv.client.CsvReader
import com.github.doyaaaaaken.kotlincsv.client.CsvWriter
import ru.yarsu.web.routes.reformatListToCsv
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME
import java.util.UUID.fromString
import kotlin.concurrent.thread
import kotlin.system.exitProcess

// A
fun main(args: Array<String>) {
    val httpServer = HTTPServerCommand()

    val commander: JCommander =
        JCommander
            .newBuilder()
            .addObject(httpServer)
            .build()

    try {
        commander.parse(*args)
        val command: String? = commander.parsedCommand

        if (command == null) {
            val swgStorage = checkingFileAndSwgStorageCreation(httpServer.swgFile)
            val employeeStorage = checkingFileAndEmployeesStorageCreation(httpServer.usersFile)
            val truckStorage = checkingFileAndTrucksStorageCreation(httpServer.dumpTrucksFile)

            val myThread =
                thread(start = false) {
                    writeSwgFile(swgStorage, httpServer.swgFile)
                    writeEmployeesFile(employeeStorage, httpServer.usersFile)
                    writeTrucksFile(truckStorage, httpServer.dumpTrucksFile)
                }
            Runtime.getRuntime().addShutdownHook(myThread)

            httpServer.startServer(swgStorage, employeeStorage, truckStorage)
            println("Сервер запущен")
        }
    } catch (e: Exception) {
        println(e.message)
        commander.usage()
        exitProcess(1)
    }
}

// A
fun checkingFileAndEmployeesStorageCreation(fileString: String?): EmployeeStorage {
    if (fileString == null) {
        exitProcess(1)
    }
    var file: String = fileString
    file = file.removeSurrounding("\"")
    if (File(file).isFile) {
        return EmployeeStorage(readEmployeesFile(File(file)))
    } else {
        throw IllegalArgumentException("Error: file not found «$fileString»")
    }
}

// A
fun checkingFileAndTrucksStorageCreation(fileString: String?): DumpTruckStorage {
    if (fileString == null) {
        exitProcess(1)
    }
    var file: String = fileString
    file = file.removeSurrounding("\"")
    if (File(file).isFile) {
        return DumpTruckStorage(readTrucksFile(File(file)))
    } else {
        throw IllegalArgumentException("Error: file not found «$fileString»")
    }
}

// A
fun readEmployeesFile(file: File): List<Employee> {
    val text = CsvReader().readAllWithHeader(file)

    return text.mapNotNull { item ->
        val name = item["Name"] ?: return@mapNotNull null
        val position = item["Position"] ?: return@mapNotNull null
        val regDate =
            item["RegistrationDateTime"]?.let { LocalDateTime.parse(it, ISO_LOCAL_DATE_TIME) } ?: return@mapNotNull null
        val email = item["Email"] ?: return@mapNotNull null

        Employee(fromString(item["Id"]), name, position, regDate, email)
    }
}

// A
fun readTrucksFile(file: File): List<DumpTruck> {
    val text = CsvReader().readAllWithHeader(file)

    return text.mapNotNull { item ->
        val model = item["Model"] ?: return@mapNotNull null
        val registration = item["Registration"] ?: return@mapNotNull null
        val capacity = item["Capacity"]?.toDouble() ?: return@mapNotNull null
        val volume = item["Volume"]?.toDouble() ?: return@mapNotNull null

        DumpTruck(fromString(item["Id"]), model, registration, capacity, volume)
    }
}

// A
fun readSwgFile(file: File): List<Swg> {
    val text = CsvReader().readAllWithHeader(file)

    return text.mapNotNull { item ->
        val title = item["Title"] ?: return@mapNotNull null
        val swg: TypeSwg = TypeSwg.entries.find { it.russianName == item["SWG"] } ?: return@mapNotNull null
        val measure: UnitOfMeasurement =
            UnitOfMeasurement.entries.find { it.russianName == item["Measure"] } ?: return@mapNotNull null
        val count = item["Count"]?.toDouble() ?: return@mapNotNull null
        val price = item["Price"]?.toDouble() ?: return@mapNotNull null
        val cost = item["Cost"]?.toDouble() ?: return@mapNotNull null
        val shipmentDateTime =
            item["ShipmentDateTime"]?.let { LocalDateTime.parse(it.trim(), ISO_LOCAL_DATE_TIME) }
                ?: return@mapNotNull null

        Swg(
            fromString(item["Id"]),
            title,
            swg,
            measure,
            count,
            price,
            cost,
            shipmentDateTime,
            fromString(item["DumpTruck"]),
            item["Washing"].toBoolean(),
            fromString(item["Manager"]),
        )
    }.filter { it.count > 0 && it.price > 0 && it.cost > 0 }
}

// A
fun checkingFileAndSwgStorageCreation(fileString: String?): SwgStorage {
    if (fileString == null) {
        exitProcess(1)
    }
    var file: String = fileString
    file = file.removeSurrounding("\"")
    if (File(file).isFile) {
        return SwgStorage(readSwgFile(File(file)))
    } else {
        throw IllegalArgumentException("Error: file not found «$fileString»")
    }
}

// A
fun writeEmployeesFile(
    storage: EmployeeStorage,
    file: String?,
) {
    val fileObject = File(file.toString())
    if (!fileObject.exists()) {
        fileObject.createNewFile()
    }

    val text = mutableListOf(mutableListOf<String>())
    text.add(mutableListOf("Id", "Name", "Position", "RegistrationDateTime", "Email"))
    val users = storage.getEmployeesListList()
    for (item in users) {
        text.add(item.toMutableList())
    }
    CsvWriter().writeAll(text, fileObject)
}

// A
fun writeSwgFile(
    storage: SwgStorage,
    file: String?,
) {
    val fileObject = File(file.toString())
    if (!fileObject.exists()) {
        fileObject.createNewFile()
    }

    val text = mutableListOf(mutableListOf<String>())
    text.add(
        mutableListOf(
            "Id",
            "Title",
            "SWG",
            "Measure",
            "Count",
            "Price",
            "Cost",
            "ShipmentDateTime",
            "DumpTruck",
            "Washing",
            "Manager",
        ),
    )
    val acts = reformatListToCsv(storage.getSwgList())
    for (item in acts) {
        text.add(item.toMutableList())
    }
    CsvWriter().writeAll(text, fileObject)
}

// A
fun writeTrucksFile(
    storage: DumpTruckStorage,
    file: String?,
) {
    val fileObject = File(file.toString())
    if (!fileObject.exists()) {
        fileObject.createNewFile()
    }

    val text = mutableListOf(mutableListOf<String>())
    text.add(mutableListOf("Id", "Model", "Registration", "Capacity", "Volume"))
    val trucks = storage.getTrucksListList()
    for (item in trucks) {
        text.add(item.toMutableList())
    }
    CsvWriter().writeAll(text, fileObject)
}

package com.androidaccelerator.p11.ch05

import androidx.annotation.RequiresApi
import androidx.appfunctions.AppFunctionDeclaration
import androidx.appfunctions.AppFunctionElementNotFoundException
import androidx.appfunctions.AppFunctionInvalidArgumentException
import androidx.appfunctions.AppFunctionSerializable
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

/** A house plant. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class PlantInfo(
    /** The id of the plant. */
    val id: String,
    /** The name that the user gave it. */
    val name: String,
)

/** KSP reads this class and writes PlantFunctionService and the XML that the system indexes. */
@RequiresApi(36)
@AppFunctionServiceEntryPoint(
    serviceName = "PlantFunctionService",
    appFunctionXmlFileName = "plant_functions",
)
abstract class BasePlantFunctionService : AppFunctionService() {

    /**
     * Lists the plants that need water today.
     *
     * @param limit The largest number of plants to return. Zero means ten.
     * @return The thirsty plants. Empty when no plant needs water.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun findThirstyPlants(limit: Int): List<PlantInfo> = withContext(Dispatchers.IO) {
        thirstyPlants(limit, LocalDate.now())
    }

    /**
     * Writes down that a plant got water today.
     *
     * @param plantId The id of the plant.
     * @return The plant that got water.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun markPlantAsWatered(plantId: String): PlantInfo = withContext(Dispatchers.IO) {
        markWatered(plantId, LocalDate.now())
    }
}

// The real work is plain Kotlin. It checks everything, because a language model fills in the values.
fun thirstyPlants(limit: Int, today: LocalDate): List<PlantInfo> =
    Plants.thirsty(today).take(if (limit <= 0) 10 else limit.coerceAtMost(50)).map { PlantInfo(it.id, it.name) }

fun markWatered(plantId: String, today: LocalDate): PlantInfo {
    if (plantId.isBlank()) throw AppFunctionInvalidArgumentException("The plant id is empty.")
    val plant = Plants.water(plantId, today)
        ?: throw AppFunctionElementNotFoundException("There is no plant with the id $plantId.")
    return PlantInfo(plant.id, plant.name)
}

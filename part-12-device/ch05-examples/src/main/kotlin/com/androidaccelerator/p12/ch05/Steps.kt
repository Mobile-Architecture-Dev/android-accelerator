package com.androidaccelerator.p12.ch05

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.LocalDate

val STEPS_PERMISSIONS = setOf(HealthPermission.getReadPermission(StepsRecord::class))

sealed interface Steps {
    data class Known(val count: Long) : Steps
    /** Ask with PermissionController.createRequestPermissionResultContract(). */
    data object NotAllowed : Steps
    data object NoHealthConnect : Steps
}

suspend fun Context.stepsToday(): Steps {
    if (HealthConnectClient.getSdkStatus(this) != HealthConnectClient.SDK_AVAILABLE) return Steps.NoHealthConnect
    val client = HealthConnectClient.getOrCreate(this)
    if (!client.permissionController.getGrantedPermissions().containsAll(STEPS_PERMISSIONS)) return Steps.NotAllowed

    val today = client.aggregate( // 👈 phone and watch both count. Only this doesn't count twice
        AggregateRequest(
            metrics = setOf(StepsRecord.COUNT_TOTAL),
            timeRangeFilter = TimeRangeFilter.after(LocalDate.now().atStartOfDay()),
        ),
    )
    return Steps.Known(today[StepsRecord.COUNT_TOTAL] ?: 0)
}

package com.example.runup.data.repository

import com.example.runup.data.remote.FirebaseCall
import com.example.runup.data.remote.dto.TrainingActivityDto
import com.example.runup.domain.model.AppError
import com.example.runup.domain.model.DataResult
import com.example.runup.domain.model.LocationPoint
import com.example.runup.domain.model.TrainingActivity
import com.example.runup.domain.model.TrainingActivityDraft
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import kotlin.math.ceil

class TrainingRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {

    suspend fun saveActivity(activityId: String, draft: TrainingActivityDraft): DataResult<String> {
        val userId = auth.currentUser?.uid ?: return DataResult.Failure(AppError.SessionExpired)
        val dto = TrainingActivityDto.fromDraft(draft.copy(route = limitRoute(draft.route)))
        return FirebaseCall.execute {
            activities(userId).document(activityId).set(dto.toMap()).await()
            activityId
        }
    }

    suspend fun getActivities(): DataResult<List<TrainingActivity>> {
        val userId = auth.currentUser?.uid ?: return DataResult.Failure(AppError.SessionExpired)
        val result = FirebaseCall.execute {
            activities(userId)
                .orderBy(TrainingActivityDto.FIELD_STARTED_AT, Query.Direction.DESCENDING)
                .get()
                .await()
        }
        return when (result) {
            is DataResult.Failure -> result
            is DataResult.Success -> {
                val activities = result.data.documents.map { document ->
                    TrainingActivityDto.fromSnapshot(document)?.toDomain(document.id)
                        ?: return DataResult.Failure(AppError.InvalidData)
                }
                DataResult.Success(activities)
            }
        }
    }

    suspend fun getActivity(activityId: String): DataResult<TrainingActivity> {
        val userId = auth.currentUser?.uid ?: return DataResult.Failure(AppError.SessionExpired)
        val result = FirebaseCall.execute { activities(userId).document(activityId).get().await() }
        return when (result) {
            is DataResult.Failure -> result
            is DataResult.Success -> {
                val document = result.data
                if (!document.exists()) return DataResult.Failure(AppError.NotFound)
                TrainingActivityDto.fromSnapshot(document)
                    ?.let { DataResult.Success(it.toDomain(document.id)) }
                    ?: DataResult.Failure(AppError.InvalidData)
            }
        }
    }

    private fun limitRoute(route: List<LocationPoint>): List<LocationPoint> {
        if (route.size <= MAX_ROUTE_POINTS) return route
        val step = ceil(route.size / MAX_ROUTE_POINTS.toDouble()).toInt()
        val sampled = route.filterIndexed { index, _ -> index % step == 0 }
        return if (sampled.last() == route.last()) sampled else sampled + route.last()
    }

    private fun activities(userId: String): CollectionReference = firestore
        .collection(ProfileRepository.USERS_COLLECTION)
        .document(userId)
        .collection(ACTIVITIES_COLLECTION)

    private companion object {
        const val ACTIVITIES_COLLECTION = "activities"
        const val MAX_ROUTE_POINTS = 2_000
    }
}

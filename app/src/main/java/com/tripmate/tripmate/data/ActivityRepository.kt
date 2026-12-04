package com.tripmate.tripmate.data

import kotlinx.coroutines.flow.Flow

class ActivityRepository(private val activityDao: ActivityDao) {
    val allActivities: Flow<List<Activity>> = activityDao.getAllActivities()

    fun getActivitiesForTrip(tripId: Int): Flow<List<Activity>> =
        activityDao.getActivitiesForTrip(tripId)

    suspend fun getActivityById(id: Int): Activity? =
        activityDao.getActivityById(id)

    suspend fun insert(activity: Activity) {
        activityDao.insertActivity(activity)
    }

    suspend fun update(activity: Activity) {
        activityDao.updateActivity(activity)
    }

    suspend fun delete(activity: Activity) {
        activityDao.deleteActivity(activity)
    }
}



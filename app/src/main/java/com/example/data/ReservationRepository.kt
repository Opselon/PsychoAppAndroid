package com.example.data

import kotlinx.coroutines.flow.Flow

class ReservationRepository(private val reservationDao: ReservationDao) {
    val allReservations: Flow<List<Reservation>> = reservationDao.getAllReservations()

    suspend fun insert(reservation: Reservation) {
        reservationDao.insertReservation(reservation)
    }

    suspend fun delete(id: Long) {
        reservationDao.deleteReservationById(id)
    }
}

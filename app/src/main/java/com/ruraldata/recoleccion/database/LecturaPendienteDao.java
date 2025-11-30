package com.ruraldata.recoleccion.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface LecturaPendienteDao {
    @Insert
    void insert(LecturaPendiente lectura);

    @Update
    void update(LecturaPendiente lectura);

    @Query("SELECT * FROM lecturas_pendientes WHERE sincronizado = 0")
    List<LecturaPendiente> getLecturasNoSincronizadas();

    @Query("DELETE FROM lecturas_pendientes WHERE sincronizado = 1")
    void deleteSincronizadas();

    @Query("SELECT COUNT(*) FROM lecturas_pendientes WHERE medidorId = :medidorId AND sincronizado = 0")
    int countLecturasParaMedidor(int medidorId);
}

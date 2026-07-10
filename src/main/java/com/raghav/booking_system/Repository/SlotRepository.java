package com.raghav.booking_system.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.raghav.booking_system.Entity.Slot;

import jakarta.persistence.LockModeType;

@Repository
public interface SlotRepository extends JpaRepository<Slot, Long>{

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Slot s WHERE s.id = :id")
    Optional<Slot> findSlotByIdForUpdate(Long id);

}
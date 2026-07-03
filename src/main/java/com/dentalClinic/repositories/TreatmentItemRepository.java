package com.dentalClinic.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dentalClinic.entities.TreatmentItem;

public interface TreatmentItemRepository extends JpaRepository<TreatmentItem, Long> {

}

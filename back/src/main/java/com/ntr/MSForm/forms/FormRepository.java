package com.ntr.MSForm.forms;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FormRepository extends JpaRepository<Form, UUID> {
	List<Form> findAllByTeam_Id(Long teamId);
}

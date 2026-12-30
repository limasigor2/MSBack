package com.ntr.MSForm.forms;

import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FormDraftRepository extends JpaRepository<FormDraft, UUID> {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select draft from FormDraft draft where draft.formId = :formId")
	Optional<FormDraft> findLockedByFormId(@Param("formId") UUID formId);
}

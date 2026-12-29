package com.ntr.MSForm.teams;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamMembershipRepository extends JpaRepository<TeamMembership, Long> {

	List<TeamMembership> findAllByPerson_IdAndActiveTrue(Long personId);

	List<TeamMembership> findAllByPerson_IdAndRemovedByPersonDeletionTrue(Long personId);

	List<TeamMembership> findAllByTeam_IdAndActiveTrue(Long teamId);

	Optional<TeamMembership> findByTeam_IdAndPerson_Id(Long teamId, Long personId);
}

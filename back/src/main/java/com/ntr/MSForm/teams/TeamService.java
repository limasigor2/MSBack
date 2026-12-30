package com.ntr.MSForm.teams;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.ntr.MSForm.people.Person;
import com.ntr.MSForm.people.PersonRepository;
import com.ntr.MSForm.people.PersonRole;
import com.ntr.MSForm.teams.api.TeamCreateRequest;
import com.ntr.MSForm.teams.api.ManagerTeamCreateRequest;
import com.ntr.MSForm.teams.api.TeamPersonResponse;
import com.ntr.MSForm.teams.api.TeamRenameRequest;
import com.ntr.MSForm.teams.api.TeamResponse;
import com.ntr.MSForm.teams.api.TeamSummaryResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TeamService {

	private final TeamRepository teamRepository;
	private final TeamMembershipRepository membershipRepository;
	private final PersonRepository personRepository;

	public TeamService(
			TeamRepository teamRepository,
			TeamMembershipRepository membershipRepository,
			PersonRepository personRepository) {
		this.teamRepository = teamRepository;
		this.membershipRepository = membershipRepository;
		this.personRepository = personRepository;
	}

	@Transactional
	public TeamResponse create(TeamCreateRequest request) {
		Set<Long> managerIds = new LinkedHashSet<>(request.managerIds());
		if (managerIds.isEmpty()) {
			throw new TeamValidationException("At least one active manager is required.");
		}

		Team team = teamRepository.save(new Team(request.name().trim(), true));
		for (Long managerId : managerIds) {
			addPerson(team, managerId, PersonRole.MANAGER);
		}
		return toResponse(team);
	}

	@Transactional(readOnly = true)
	public TeamResponse get(long id) {
		return toResponse(findTeam(id));
	}

	@Transactional(readOnly = true)
	public List<TeamResponse> list() {
		return teamRepository.findAll().stream().map(this::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public List<TeamSummaryResponse> listForManager(long userId, List<String> roles) {
		requireManager(userId, roles);
		return membershipRepository.findAllByPerson_IdAndActiveTrue(userId).stream()
				.map(TeamMembership::getTeam)
				.distinct()
				.map(team -> new TeamSummaryResponse(team.getId(), team.getName(), team.isActive()))
				.toList();
	}

	@Transactional
	public TeamResponse createForManager(
			ManagerTeamCreateRequest request,
			long userId,
			List<String> roles) {
		requireManager(userId, roles);
		Team team = teamRepository.save(new Team(request.name().trim(), true));
		addPerson(team, userId, PersonRole.MANAGER);
		return toResponse(team);
	}

	@Transactional(readOnly = true)
	public Object getForUser(long id, Long userId, List<String> roles) {
		Team team = findTeam(id);
		Person user = personRepository.findById(userId)
				.filter(Person::isActive)
				.orElseThrow(TeamAccessException::new);
		boolean admin = roles.contains("ADMIN");
		boolean manager = roles.contains("MANAGER");
		boolean employee = roles.contains("EMPLOYEE");
		boolean associated = membershipRepository
				.findByTeam_IdAndPerson_Id(team.getId(), user.getId())
				.map(TeamMembership::isActive)
				.orElse(false);

		if (admin) {
			return toResponse(team);
		}
		if (!team.isActive()) {
			if (manager && associated) {
				return new TeamSummaryResponse(team.getId(), team.getName(), false);
			}
			throw new TeamAccessException();
		}
		if (manager && associated) {
			return toResponse(team);
		}
		if (employee && associated) {
			return new TeamSummaryResponse(team.getId(), team.getName(), true);
		}
		throw new TeamAccessException();
	}

	@Transactional
	public TeamResponse rename(long id, TeamRenameRequest request) {
		Team team = findTeamForUpdate(id);
		requireActive(team);
		team.rename(request.name().trim());
		return toResponse(teamRepository.save(team));
	}

	@Transactional
	public TeamResponse renameForManager(
			long id,
			TeamRenameRequest request,
			long userId,
			List<String> roles) {
		Team team = requireManagedTeamForUpdate(id, userId, roles);
		requireActive(team);
		team.rename(request.name().trim());
		return toResponse(teamRepository.save(team));
	}

	@Transactional
	public void delete(long id) {
		Team team = findTeamForUpdate(id);
		if (!team.isActive()) {
			return;
		}
		team.setActive(false);
		teamRepository.save(team);
	}

	@Transactional
	public void deleteForManager(long id, long userId, List<String> roles) {
		Team team = requireManagedTeamForUpdate(id, userId, roles);
		requireActive(team);
		team.setActive(false);
		teamRepository.save(team);
	}

	@Transactional
	public TeamResponse restore(long id) {
		Team team = findTeamForUpdate(id);
		if (!team.isActive()) {
			team.setActive(true);
			teamRepository.save(team);
		}
		return toResponse(team);
	}

	@Transactional
	public TeamResponse addEmployee(long teamId, long personId) {
		Team team = findTeamForUpdate(teamId);
		requireActive(team);
		addPerson(team, personId, PersonRole.EMPLOYEE);
		return toResponse(team);
	}

	@Transactional
	public TeamResponse addEmployeeForManager(
			long teamId,
			long personId,
			long userId,
			List<String> roles) {
		Team team = requireManagedTeamForUpdate(teamId, userId, roles);
		requireActive(team);
		addPerson(team, personId, PersonRole.EMPLOYEE);
		return toResponse(team);
	}

	@Transactional
	public void removeEmployee(long teamId, long personId) {
		Team team = findTeamForUpdate(teamId);
		requireActive(team);
		removePerson(team, personId, PersonRole.EMPLOYEE);
	}

	@Transactional
	public void removeEmployeeForManager(
			long teamId,
			long personId,
			long userId,
			List<String> roles) {
		Team team = requireManagedTeamForUpdate(teamId, userId, roles);
		requireActive(team);
		removePerson(team, personId, PersonRole.EMPLOYEE);
	}

	@Transactional
	public TeamResponse addManager(long teamId, long personId) {
		Team team = findTeamForUpdate(teamId);
		requireActive(team);
		addPerson(team, personId, PersonRole.MANAGER);
		return toResponse(team);
	}

	@Transactional
	public TeamResponse addManagerForManager(
			long teamId,
			long personId,
			long userId,
			List<String> roles) {
		Team team = requireManagedTeamForUpdate(teamId, userId, roles);
		requireActive(team);
		addPerson(team, personId, PersonRole.MANAGER);
		return toResponse(team);
	}

	@Transactional
	public void removeManager(long teamId, long personId) {
		Team team = findTeamForUpdate(teamId);
		requireActive(team);
		removePerson(team, personId, PersonRole.MANAGER);
	}

	@Transactional
	public void removeManagerForManager(
			long teamId,
			long personId,
			long userId,
			List<String> roles) {
		Team team = requireManagedTeamForUpdate(teamId, userId, roles);
		requireActive(team);
		removePerson(team, personId, PersonRole.MANAGER);
	}

	private void addPerson(Team team, long personId, PersonRole role) {
		Person person = personRepository.findById(personId)
				.filter(candidate -> candidate.getRole() == role)
				.filter(Person::isActive)
				.orElseThrow(() -> new TeamValidationException(
						role == PersonRole.MANAGER
								? "Every managerId must identify an active manager."
								: "Employee not found or inactive."));

		membershipRepository.findByTeam_IdAndPerson_Id(team.getId(), personId)
				.ifPresentOrElse(TeamMembership::activate,
						() -> membershipRepository.save(new TeamMembership(person, team)));
	}

	private void removePerson(Team team, long personId, PersonRole role) {
		Person person = personRepository.findById(personId)
				.filter(candidate -> candidate.getRole() == role)
				.orElseThrow(() -> new TeamValidationException(
						role == PersonRole.MANAGER
								? "The person is not a manager."
								: "The person is not an employee."));
		membershipRepository.findByTeam_IdAndPerson_Id(team.getId(), person.getId())
				.ifPresent(TeamMembership::removeManually);
	}

	private Team findTeam(long id) {
		return teamRepository.findById(id).orElseThrow(TeamNotFoundException::new);
	}

	private Team findTeamForUpdate(long id) {
		return teamRepository.findLockedById(id).orElseThrow(TeamNotFoundException::new);
	}

	private void requireManager(long userId, List<String> roles) {
		if (roles == null || !roles.contains("MANAGER")) {
			throw new TeamAccessException();
		}
		personRepository.findById(userId)
				.filter(Person::isActive)
				.filter(person -> person.getRole() == PersonRole.MANAGER)
				.orElseThrow(TeamAccessException::new);
	}

	private Team requireManagedTeamForUpdate(
			long teamId,
			long userId,
			List<String> roles) {
		requireManager(userId, roles);
		Team team = findTeamForUpdate(teamId);
		boolean associated = membershipRepository
				.findByTeam_IdAndPerson_Id(teamId, userId)
				.map(TeamMembership::isActive)
				.orElse(false);
		if (!associated) {
			throw new TeamAccessException();
		}
		return team;
	}

	private static void requireActive(Team team) {
		if (!team.isActive()) {
			throw new TeamValidationException("Inactive teams cannot be changed.");
		}
	}

	private TeamResponse toResponse(Team team) {
		List<TeamMembership> memberships =
				membershipRepository.findAllByTeam_IdAndActiveTrue(team.getId());
		List<TeamPersonResponse> managers = memberships.stream()
				.map(TeamMembership::getPerson)
				.filter(person -> person.getRole() == PersonRole.MANAGER)
				.filter(Person::isActive)
				.distinct()
				.map(this::toPersonResponse)
				.toList();
		List<TeamPersonResponse> employees = memberships.stream()
				.map(TeamMembership::getPerson)
				.filter(person -> person.getRole() == PersonRole.EMPLOYEE)
				.filter(Person::isActive)
				.distinct()
				.map(this::toPersonResponse)
				.toList();
		return new TeamResponse(team.getId(), team.getName(), team.isActive(), managers, employees);
	}

	private TeamPersonResponse toPersonResponse(Person person) {
		return new TeamPersonResponse(person.getId(), person.getName(), person.getEmail(), person.isActive());
	}
}

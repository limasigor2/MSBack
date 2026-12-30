package com.ntr.MSForm;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;
import java.util.zip.CRC32;
import java.util.zip.DeflaterOutputStream;

import javax.imageio.ImageIO;
import com.ntr.MSForm.auth.api.LoginRequest;
import com.ntr.MSForm.auth.api.TokenResponse;
import com.ntr.MSForm.people.Person;
import com.ntr.MSForm.people.PersonRepository;
import com.ntr.MSForm.people.PersonRole;
import com.ntr.MSForm.teams.Team;
import com.ntr.MSForm.teams.TeamMembership;
import com.ntr.MSForm.teams.TeamMembershipRepository;
import com.ntr.MSForm.teams.TeamRepository;
import com.ntr.MSForm.forms.FormRepository;
import com.ntr.MSForm.forms.FormDraftRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class FormApiIntegrationTests {

	@LocalServerPort
	private int port;

	@Autowired private PersonRepository personRepository;
	@Autowired private TeamRepository teamRepository;
	@Autowired private TeamMembershipRepository membershipRepository;
	@Autowired private FormRepository formRepository;
	@Autowired private FormDraftRepository draftRepository;
	@Autowired private PasswordEncoder passwordEncoder;

	private RestTestClient client;
	private Person manager;
	private Team team;
	private HttpHeaders managerHeaders;

	@BeforeEach
	void setUp() {
		client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
		draftRepository.deleteAll();
		formRepository.deleteAll();
		membershipRepository.deleteAll();
		teamRepository.deleteAll();
		personRepository.deleteAll();

		manager = personRepository.save(new Person(
				"Manager", "form-manager@example.com", "555-1000",
				PersonRole.MANAGER, passwordEncoder.encode("manager-password")));
		team = teamRepository.save(new Team("Equipe Alfa", true));
		membershipRepository.save(new TeamMembership(manager, team));
		managerHeaders = authenticatedHeaders("form-manager@example.com", "manager-password");
	}

	@Test
	void createListReloadUpdateAndRejectStaleConditionalWrite() {
		UUID formId = UUID.randomUUID();
		Map<String, Object> document = Map.of(
				"title", "",
				"description", "Descrição",
				"sections", List.of(Map.of(
						"id", UUID.randomUUID().toString(),
						"title", "Seção",
						"questions", List.of(Map.of(
								"id", UUID.randomUUID().toString(),
								"type", "TEXT",
								"prompt", "Observação",
								"required", false,
								"options", List.of(),
								"scaleLabels", List.of())))));

		RestTestClient.ResponseSpec created = client.put()
				.uri("/api/teams/" + team.getId() + "/forms/" + formId + "/draft")
				.headers(headers -> headers.addAll(managerHeaders))
				.header(HttpHeaders.IF_NONE_MATCH, "*")
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("document", document))
				.exchange()
				.expectStatus().isCreated();

		String etag = created.returnResult(String.class).getResponseHeaders().getETag();
		assertThat(etag).isNotNull();

		String list = client.get()
				.uri("/api/teams/" + team.getId() + "/forms")
				.headers(headers -> headers.addAll(managerHeaders))
				.exchange()
				.expectStatus().isOk()
				.returnResult(String.class)
				.getResponseBody();
		assertThat(list).contains("Sem título").contains(formId.toString());

		Map<String, Object> updated = Map.of(
				"title", "Avaliação",
				"description", "Descrição",
				"sections", document.get("sections"));
		RestTestClient.ResponseSpec updatedResponse = client.put()
				.uri("/api/teams/" + team.getId() + "/forms/" + formId + "/draft")
				.headers(headers -> headers.addAll(managerHeaders))
				.header(HttpHeaders.IF_MATCH, etag)
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("document", updated))
				.exchange()
				.expectStatus().isOk();
		String newEtag = updatedResponse.returnResult(String.class).getResponseHeaders().getETag();
		assertThat(newEtag).isNotEqualTo(etag);

		client.put()
				.uri("/api/teams/" + team.getId() + "/forms/" + formId + "/draft")
				.headers(headers -> headers.addAll(managerHeaders))
				.header(HttpHeaders.IF_MATCH, etag)
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("document", document))
				.exchange()
				.expectStatus().isEqualTo(412);

		client.put()
				.uri("/api/teams/" + team.getId() + "/forms/" + UUID.randomUUID() + "/draft")
				.headers(headers -> headers.addAll(managerHeaders))
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("document", document))
				.exchange()
				.expectStatus().isEqualTo(428);

		client.get()
				.uri("/api/teams/" + team.getId() + "/forms/" + UUID.randomUUID() + "/draft")
				.headers(headers -> headers.addAll(managerHeaders))
				.exchange()
				.expectStatus().isNotFound();
	}

	@Test
	void concurrentWritesFromTheSameRevisionCommitOnlyOne() {
		for (int attempt = 0; attempt < 10; attempt++) {
			String draftUri = "/api/teams/" + team.getId() + "/forms/" + UUID.randomUUID() + "/draft";
			String etag = client.put()
					.uri(draftUri)
					.headers(headers -> headers.addAll(managerHeaders))
					.header(HttpHeaders.IF_NONE_MATCH, "*")
					.contentType(MediaType.APPLICATION_JSON)
					.body(Map.of("document", Map.of("title", "base", "sections", List.of())))
					.exchange()
					.expectStatus().isCreated()
					.returnResult(String.class)
					.getResponseHeaders()
					.getETag();

			CyclicBarrier start = new CyclicBarrier(2);
			List<CompletableFuture<Integer>> writes = List.of("primeira", "segunda").stream()
					.map(title -> CompletableFuture.supplyAsync(() -> {
						awaitBarrier(start);
						return client.put()
								.uri(draftUri)
								.headers(headers -> headers.addAll(managerHeaders))
								.header(HttpHeaders.IF_MATCH, etag)
								.contentType(MediaType.APPLICATION_JSON)
								.body(Map.of("document", Map.of("title", title, "sections", List.of())))
								.exchange()
								.returnResult(String.class)
								.getStatus()
								.value();
					}))
					.toList();
			List<Integer> statuses = writes.stream().map(CompletableFuture::join).toList();

			assertThat(statuses).containsExactlyInAnyOrder(200, 412);
			String saved = client.get()
					.uri(draftUri)
					.headers(headers -> headers.addAll(managerHeaders))
					.exchange()
					.expectStatus().isOk()
					.returnResult(String.class)
					.getResponseBody();
			assertThat(saved)
					.contains(statuses.get(0) == 200 ? "primeira" : "segunda")
					.contains("\"status\":\"DRAFT\"");
		}
	}

	private static void awaitBarrier(CyclicBarrier barrier) {
		try {
			barrier.await(10, TimeUnit.SECONDS);
		} catch (Exception exception) {
			throw new IllegalStateException(exception);
		}
	}

	@Test
	void persistsPromptAndAnswerImagesAtTheOneMebibyteLimit() throws IOException {
		BufferedImage pixel = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
		ByteArrayOutputStream jpegOutput = new ByteArrayOutputStream();
		ImageIO.write(pixel, "jpg", jpegOutput);
		String encodedJpeg = Base64.getEncoder().encodeToString(jpegOutput.toByteArray());
		byte[] pngBytes = createPngAtSize(1_048_576);
		assertThat(pngBytes).hasSize(1_048_576);
		String encodedImage = Base64.getEncoder().encodeToString(pngBytes);
		UUID formId = UUID.randomUUID();
		Map<String, Object> document = Map.of(
				"title", "Imagem",
				"description", "",
				"sections", List.of(Map.of(
						"id", "section",
						"title", "Seção",
						"questions", List.of(Map.of(
								"id", "question",
								"type", "IMAGE",
								"prompt", "Anexe uma imagem",
								"required", false,
								"promptImage", Map.of(
										"mediaType", "image/jpeg",
										"dataBase64", encodedJpeg),
								"answerImage", Map.of(
										"mediaType", "image/png",
										"dataBase64", encodedImage),
								"options", List.of(),
								"scaleLabels", List.of())))));

		client.put()
				.uri("/api/teams/" + team.getId() + "/forms/" + formId + "/draft")
				.headers(headers -> headers.addAll(managerHeaders))
				.header(HttpHeaders.IF_NONE_MATCH, "*")
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("document", document))
				.exchange()
				.expectStatus().isCreated();

		String savedDocument = client.get()
				.uri("/api/teams/" + team.getId() + "/forms/" + formId + "/draft")
				.headers(headers -> headers.addAll(managerHeaders))
				.exchange()
				.expectStatus().isOk()
				.returnResult(String.class)
				.getResponseBody();
		assertThat(savedDocument)
				.contains("\"promptImage\"")
				.contains(encodedJpeg)
				.contains("\"answerImage\"")
				.contains(encodedImage);
	}

	private static byte[] createPngAtSize(int size) throws IOException {
		ByteArrayOutputStream bytes = new ByteArrayOutputStream(size);
		DataOutputStream output = new DataOutputStream(bytes);
		output.write(new byte[] {(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a});
		writePngChunk(output, "IHDR", new byte[] {
				0, 0, 0, 1, 0, 0, 0, 1, 8, 6, 0, 0, 0});
		ByteArrayOutputStream compressedPixel = new ByteArrayOutputStream();
		try (DeflaterOutputStream compressed = new DeflaterOutputStream(compressedPixel)) {
			compressed.write(new byte[] {0, 0, 0, 0, 0});
		}
		writePngChunk(output, "IDAT", compressedPixel.toByteArray());

		int textLength = size - bytes.size() - 24;
		byte[] text = new byte[textLength];
		byte[] keyword = "padding\0".getBytes(StandardCharsets.ISO_8859_1);
		System.arraycopy(keyword, 0, text, 0, keyword.length);
		Arrays.fill(text, keyword.length, text.length, (byte) 'x');
		writePngChunk(output, "tEXt", text);
		writePngChunk(output, "IEND", new byte[0]);
		return bytes.toByteArray();
	}

	private static void writePngChunk(DataOutputStream output, String type, byte[] data) throws IOException {
		byte[] typeBytes = type.getBytes(StandardCharsets.US_ASCII);
		CRC32 crc = new CRC32();
		crc.update(typeBytes);
		crc.update(data);
		output.writeInt(data.length);
		output.write(typeBytes);
		output.write(data);
		output.writeInt((int) crc.getValue());
	}

	@Test
	void inactiveTeamRejectsWritesAndOversizedImageKeepsNoDraft() {
		team.setActive(false);
		teamRepository.save(team);
		UUID formId = UUID.randomUUID();
		Map<String, Object> document = Map.of("title", "Avaliação", "description", "", "sections", List.of());

		client.put()
				.uri("/api/teams/" + team.getId() + "/forms/" + formId + "/draft")
				.headers(headers -> headers.addAll(managerHeaders))
				.header(HttpHeaders.IF_NONE_MATCH, "*")
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("document", document))
				.exchange()
				.expectStatus().isForbidden()
				.expectBody()
				.jsonPath("$.error").isEqualTo("team_inactive");

		team.setActive(true);
		teamRepository.save(team);
		byte[] pngBytes = new byte[1_048_577];
		Map<String, Object> oversizedImage = Map.of(
				"title", "Imagem",
				"description", "",
				"sections", List.of(Map.of(
						"id", "section",
						"title", "",
						"questions", List.of(Map.of(
								"id", "question",
								"type", "IMAGE",
								"prompt", "",
								"required", false,
								"promptImage", Map.of(
										"mediaType", "image/png",
										"dataBase64", Base64.getEncoder().encodeToString(pngBytes)),
								"options", List.of(),
								"scaleLabels", List.of())))));
		client.put()
				.uri("/api/teams/" + team.getId() + "/forms/" + UUID.randomUUID() + "/draft")
				.headers(headers -> headers.addAll(managerHeaders))
				.header(HttpHeaders.IF_NONE_MATCH, "*")
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("document", oversizedImage))
				.exchange()
				.expectStatus().isBadRequest();
		assertThat(formRepository.count()).isZero();
	}

	private HttpHeaders authenticatedHeaders(String email, String password) {
		TokenResponse token = client.post()
				.uri("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.body(new LoginRequest(email, password))
				.exchange()
				.expectStatus().isOk()
				.returnResult(TokenResponse.class)
				.getResponseBody();
		HttpHeaders headers = new HttpHeaders();
		headers.setBearerAuth(token.accessToken());
		return headers;
	}
}

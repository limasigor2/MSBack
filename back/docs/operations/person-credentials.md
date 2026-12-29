# Person credentials

The application does not create default credentials. Provision the initial administrator through the controlled operations process after Flyway has applied the database migrations.

## JWT signing key

Set `MSFORM_JWT_SECRET` to a securely generated secret with at least 32 UTF-8 bytes before starting the application. Keep the same secret across application instances, store it in the deployment secret manager, and do not commit it to source control. The application rejects startup if the secret is missing or too short.

## Provision an administrator

Create a BCrypt hash using the same `BCryptPasswordEncoder` algorithm used by the application. Never put a plaintext password in SQL, logs, or this repository. Then insert the initial administrator using the generated hash:

```sql
INSERT INTO persons (name, email, phone, password_hash, role, active)
VALUES ('Administrator', 'admin@example.com', '555-0100', '<BCrypt hash>', 'ADMIN', TRUE);
```

Employee and manager CRUD accepts only name, email, and phone. Provision their application-managed credentials through the approved operational process by setting `password_hash` to a BCrypt hash; records without a password hash cannot sign in.

Users sign in with `POST /api/auth/login` using their email and password. Issued HS256 bearer tokens carry the database person ID in `sub` and the database role in `roles`. Tokens expire after 15 minutes. Protected requests check that the person is still active, so logical deletion invalidates already-issued tokens on the next request.

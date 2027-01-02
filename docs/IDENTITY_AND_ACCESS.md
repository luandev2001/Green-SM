# Identity and Access Management

## Architecture

Keycloak is the central OpenID Connect (OIDC) identity provider for Green SM. Google is planned as an upstream social identity provider through Keycloak Identity Brokering; the Google OAuth client still needs to be configured by the project owner.

- Keycloak owns credentials, password reset, MFA, login sessions, external identity links, and platform role assignment.
- After the Google provider is configured, Google authenticates the user upstream. Green SM applications do not receive or validate Google tokens directly.
- Keycloak provisions separate public OIDC clients for Passenger Web, Admin Web, and Driver Mobile. The intended application flow is Authorization Code with PKCE (S256); frontend and native login wiring remains a follow-up task.
- The Spring Boot API is an OAuth2 Resource Server. It accepts Keycloak access tokens only.
- The API validates the token signature using the realm JWKS, exact issuer, timestamps, and the `greensm-platform-api` audience.
- Realm roles are mapped to Spring authorities: `PASSENGER` → `ROLE_PASSENGER`, `DRIVER` → `ROLE_DRIVER`, and `ADMIN` → `ROLE_ADMIN`.
- The stable external identity key is the pair `(issuer, subject)`. Email and username are profile attributes, never identity keys.

## Local development

### 1. Configure environment variables

From the repository root:

```bash
cp .env.example .env
```

Replace all placeholder passwords in `.env` with long random values. Do not commit `.env`, Google client secrets, or production credentials.

### 2. Start PostgreSQL and Keycloak

```bash
docker compose --env-file .env -f infrastructure/docker/docker-compose.yml up -d postgres keycloak-postgres keycloak
```

The Keycloak container runs `start-dev` for local development only. It uses its own PostgreSQL 18 database and imports `infrastructure/docker/keycloak/realm/green-sm-realm.json` on first realm creation.

- Admin console: http://localhost:8180/admin/
- Realm: `green-sm`
- OIDC discovery: http://localhost:8180/realms/green-sm/.well-known/openid-configuration
- Expected issuer: `http://localhost:8180/realms/green-sm`
- API audience: `greensm-platform-api`

The bootstrap admin username and password come from `KEYCLOAK_ADMIN_USERNAME` and `KEYCLOAK_ADMIN_PASSWORD`.

Realm import is an initial bootstrap mechanism. Once the realm exists in the persistent Keycloak database, editing the JSON file does not automatically reconcile the existing realm. Apply subsequent realm changes through the Admin Console or a reviewed export/import procedure.

### 3. Configure Google sign-in

Google credentials are intentionally not included in the repository or realm import.

1. In Google Cloud Console, configure the OAuth consent screen and create an OAuth 2.0 Client ID with application type **Web application**.
2. In Keycloak Admin Console, select realm `green-sm`, then **Identity Providers → Add provider → Google**.
3. Copy the Redirect URI displayed by Keycloak. For this local realm it is:
   `http://localhost:8180/realms/green-sm/broker/google/endpoint`
4. Add that exact URI to the Google OAuth client's Authorized redirect URIs.
5. Enter the Google Client ID and Client Secret in the Keycloak Google provider configuration.
6. Keep the requested scopes to `openid profile email`. Save and test the broker flow.

Google authenticates the user, then Keycloak creates or links a Keycloak identity according to the configured First Broker Login flow. Review account-linking behavior before enabling automatic linking in production. Do not link accounts solely because an unverified email string matches. Keep the Google client secret only in Keycloak's protected configuration/secret store.

### 4. Provision test users and roles

For local testing, create users in **Users** in the `green-sm` realm and assign exactly one appropriate realm role:

- Passenger: `PASSENGER`
- Verified driver: `DRIVER`
- Operations administrator: `ADMIN`

Driver and Admin roles must be granted only after the corresponding Green SM business verification/approval process. Do not let public self-registration grant privileged roles. Realm self-registration is disabled in the initial local realm.

### 5. Start the backend

The default backend issuer and audience match the local Keycloak realm. Override them for another environment:

```bash
OIDC_ISSUER_URI=https://auth.example.com/realms/green-sm
OIDC_AUDIENCE=greensm-platform-api
GREENSM_CORS_ALLOWED_ORIGINS=https://passenger.example.com,https://admin.example.com
```

Start the API using the repository Maven Wrapper:

```bash
cd backend/platform-api
./mvnw spring-boot:run
```

The public smoke endpoint is `GET /api/v1/system/ping`. An authenticated request to `GET /api/v1/auth/me` returns the selected identity claims and supported realm roles. All other undeclared API paths are denied by default.

## OIDC client registrations

The imported realm defines:

| Client ID | Type | Redirect URI | Flow |
|---|---|---|---|
| `greensm-passenger-web` | Public SPA | `http://localhost:5173/*` | Authorization Code + PKCE S256 |
| `greensm-admin-web` | Public SPA | `http://localhost:5174/*` | Authorization Code + PKCE S256 |
| `greensm-driver-mobile` | Public native app | `greensm-driver://callback` | Authorization Code + PKCE S256 |
| `greensm-platform-api` | Bearer-only resource client | None | Token audience identifier |

The `greensm-api-audience` client scope adds `greensm-platform-api` to access-token audience claims for the three application clients. The API rejects tokens that do not target this audience.

Public clients must not contain a client secret. Do not use the Resource Owner Password Credentials grant or Implicit Flow. Browser applications must use a maintained OIDC client library, validate the authorization response/state/nonce as required by the library, and avoid persistent browser storage for long-lived bearer tokens. Native login must use the system browser and PKCE, not an embedded WebView.

## Backend security behavior

- Stateless Bearer-token authentication; no server-side HTTP session is created by the API.
- JWT issuer and audience are configured through `OIDC_ISSUER_URI` and `OIDC_AUDIENCE`.
- Keycloak realm roles are allowlisted; arbitrary realm roles do not become application authorities.
- `/api/v1/admin/**` requires `ROLE_ADMIN`.
- `/api/v1/driver/**` requires `ROLE_DRIVER`.
- `/api/v1/passenger/**` requires `ROLE_PASSENGER`.
- `/api/v1/auth/**` requires any authenticated token.
- `/actuator/health/**` and `/api/v1/system/ping` are public. No other route is implicitly public.
- CORS origins are explicit and configurable; credentials are not enabled for cross-origin requests.
- The API does not accept a driver ID or user ID from request payload as authenticated identity. Application services must derive identity from the validated JWT subject and resolve the internal domain principal.

## Security and operational boundaries

- Local `start-dev` and HTTP are for developer machines only. Production must use HTTPS, Keycloak production mode, a strict public hostname, externally managed secrets, restricted admin access, database backups, health/readiness monitoring, and an HA deployment plan.
- Keycloak is a critical dependency for login, token issuance, key rotation, and refresh. Existing JWT access tokens can be validated using cached signing keys while Keycloak is temporarily unavailable, but new logins/refreshes and key rotations depend on the IdP. Define bounded token lifetimes and an operational recovery plan.
- JWT role changes do not immediately invalidate already issued self-contained access tokens. Use short access-token lifetimes and a deliberate session/logout/revocation strategy. For high-risk immediate revocation, consider token introspection or a denylist only when the security requirement justifies the availability and latency trade-off.
- Never log Authorization headers, access tokens, refresh tokens, ID tokens, Google secrets, passwords, or sensitive location claims.
- The API currently maps external identity claims but does not yet provision a Green SM passenger/driver profile or expose the driver availability/location endpoints. Those are separate application-domain tasks.
- The Keycloak database is separate from the Green SM business database to isolate identity persistence and operational ownership.
- Back up the Keycloak database before upgrades. Keycloak database migrations are not generally reversible by simply downgrading the container image; restore the matching database backup when rolling back an incompatible upgrade.

## Verification status

The Spring Security implementation and tests have been committed. Passenger/Admin Vite development ports are pinned to 5173/5174 to match their registered Keycloak redirect URIs. The web and mobile applications do not yet execute the OIDC login flow; client-side OIDC libraries, callback handling, secure token lifecycle, and logout remain follow-up work. Backend CI run 53256811683 passed Maven verify with 24 tests and no failures. Identity Infrastructure CI run 53256756325 passed Docker Compose validation, Keycloak 26.8.4 startup, realm import, OIDC discovery, and admin-API checks for all OIDC clients. Google OAuth credentials and a real browser/mobile login have not yet been configured or executed.

# Provider-neutral web deployment

This package runs the existing `index.html` frontend and `server.cjs` on an
already-authorized host. It does not provision infrastructure, configure DNS,
issue certificates, or publish anything. The image copies only those two
allowlisted files; it excludes Android assets, exported AI Studio/saved-chat
snapshots, runtime reports, personal data, credentials, and signing material.
Runtime state is supplied separately as a read-only host mount.

## Host prerequisites and security boundary

The host operator must provide Docker Compose, an existing HTTPS reverse
proxy, and an existing access-control layer. Keep the Compose-published port
bound to `127.0.0.1`; do not change it to `0.0.0.0` or expose port 8420 through
a firewall or public load balancer. The container listens on its private
interface so Docker can forward the loopback-only host port. This does not
change `node server.cjs`'s normal `127.0.0.1` default.

Configure the existing proxy to serve the frontend and forward `/api/*` to
`http://127.0.0.1:8420` on the same HTTPS origin. Apply the host's
authentication and authorization policy to the application and, at minimum,
to **every** `/api/*` path, including `/api/health` and `/api/state`. The
proxy must deny unauthenticated requests (for example with its configured
401/403 response) and must not expose a bypass route to port 8420. Do not rely
on this Node server to authenticate requests: it has no per-request
authentication. Health responses can reveal runtime status and `/api/state`
returns the preflight report. Keep both private behind the existing access
control. The proxy must terminate HTTPS; do not send credentials over HTTP.

Mount only the authorized runtime directory, readable by the container's
non-root `node` user, with host permissions appropriate to its sensitivity.
It is not copied into the image and is mounted read-only. `/api/health` is
ready only when the static root, valid `gate_status`, and valid
`odm_preflight_report.json` are all present. Missing or invalid runtime state
returns HTTP 503; do not mark the deployment ready or substitute fixtures.

## Deploy and verify

From the repository root, set `ODM_STATE_DIR` to the real, authorized runtime
directory on the host and `DEPLOY_VERSION` to a unique immutable version (for
example, the reviewed source commit). Do not use a test fixture for a live
deployment. Keep the prior image tag available for rollback.

```sh
export ODM_STATE_DIR=/absolute/path/to/authorized/odm_runtime
export DEPLOY_VERSION=REPLACE_WITH_REVIEWED_COMMIT_SHA
docker compose -f deploy/compose.yaml config
docker compose -f deploy/compose.yaml build
docker compose -f deploy/compose.yaml up -d
docker compose -f deploy/compose.yaml ps
curl -i https://your-existing-host.example/
curl -i https://your-existing-host.example/api/health
```

Use the real host name and existing proxy configuration; the example domain
above is a placeholder, not a link to publish. Verify at the host that
unauthenticated requests to `/api/health` and `/api/state` are denied and
authenticated requests reach the service. Then verify `/api/health` returns
200 only with valid runtime state and that `/api/state` returns that actual
state. The repository tests use synthetic fixtures only and do not test the
host proxy, HTTPS certificate, identity provider, or authorization policy.

Before changing the proxy route, verify its access policy and HTTPS endpoint.
The host must keep its previous known-good image tag and proxy target until
the new version passes the checks above. On failure, set `DEPLOY_VERSION` to
the previous tag and recreate the service without rebuilding; then verify the
proxy target:

```sh
export DEPLOY_VERSION=REPLACE_WITH_PREVIOUS_IMAGE_TAG
docker compose -f deploy/compose.yaml up -d --no-build
# Restore the previous proxy target using the host's change process.
```

Retain or remove the previous image and runtime mount according to host
retention policy. This repository does not back up, migrate, or roll back
runtime state; state recovery remains the host operator's responsibility.

## Archive-link integration contract

The future link from the Živý Archiv to this frontend must target
`https://steelssystem.github.io/L-EEG-Personal/`. A reciprocal Živý Archiv
link must target `https://steelssystem.github.io/`. This repository does not
change the archive repository or publish either link. Add the links only
after both destinations have been authorized, deployed, and verified to
resolve successfully; do not ship a dead or placeholder link. The archive
owner is responsible for adding and validating its reciprocal link.

## Host-dependent requirements

The host operator remains responsible for authorization to use the host,
HTTPS certificates and renewal, DNS, firewall/proxy routing, authentication
and authorization rules, private runtime-state provisioning and permissions,
availability monitoring, backups/retention, and rollback of its proxy and
runtime state. No host resources are provisioned by this repository.

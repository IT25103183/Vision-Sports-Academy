# Change log

## Corrected handover

- Replaced committed database connection values with environment-based configuration and safer SQL logging/session cookie defaults.
- Removed the hard-coded administrator and role-account fallback passwords. Initial administrator creation now uses explicitly supplied bootstrap environment variables; new passwords are hashed and checked for a 12-character minimum.
- Applied login requirements to page routes and API routes, added role-based route restrictions, rotate the session ID on login, and reject cross-origin write requests.
- Return clear HTTP 400 responses for invalid account/password inputs instead of server errors.
- Removed the permissive attendance CORS annotation and removed sample credentials from the login screen, member forms, SQL comments, and archived source copies.
- Added H2-backed application-context tests plus password and authorization tests.
- Added local run, deployment, environment-variable, backup and schema-change instructions in `README.md`.

## Verification

`mvnw.cmd clean verify` completed successfully with 47 tests, 0 failures and 0 errors. This uses H2 for automated tests; a live MySQL deployment and full browser workflows were not exercised.

## Brand refresh

- Added the supplied academy logo and applied a coordinated burgundy, charcoal and warm-neutral theme across all active pages and responsive breakpoints.
- Unified the shared navigation, form controls, tables, cards, payment screens and sign-in layout; replaced internal project labels on visible screens with academy-facing copy.


## Logout and color consistency

- Changed sidebar Logout controls to buttons that call the existing POST logout endpoint, then return to sign-in; this removes the unmapped /logout URL that produced the 404 page.
- Standardized blue/purple action colors, score accents and focus states to the academy burgundy palette. Green success and amber warning indicators remain semantic.


## Role access and linked account scope

- Added a single role policy: administrators manage all modules including fees and financial reporting; coaches access assigned player groups, training, attendance and assessments; parents and players get read-only access to linked player information and related activity.
- Applied ownership and group scoping to player, training-session, attendance and performance APIs, including direct ID lookups and mutation checks.
- Applied the same role rules to shared navigation and hid controls that do not apply to parent/player read-only pages. Added admin finance links.
- Added authorization tests for coach and player reads/writes and administrator-only fee/parent modules.
- Added restart guidance for `ERR_CONNECTION_REFUSED` to the README.

## Verification

Maven `test` completed successfully with 50 tests, 0 failures and 0 errors. Tests used the project's H2 test database. No live MySQL instance or browser role-account smoke test was available.

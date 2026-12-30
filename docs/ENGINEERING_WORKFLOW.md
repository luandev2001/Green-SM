# Engineering Workflow

## Early-development delivery policy

During foundation and active feature-development phases, implementation must not be blocked solely because CI is not green. Continue with the next engineering task when dependency compatibility and code-level correctness have been reviewed.

For each change:
1. Inspect repository conventions, dependency versions, generated code, and callers before editing.
2. Prefer pinned, compatible dependencies and avoid unnecessary dependency changes.
3. Review API signatures, platform lifecycle rules, manifest/plist configuration, and native-module Codegen contracts.
4. Run focused type checks, unit tests, static checks, or builds when the execution environment permits.
5. Record exact commands and outcomes. Mark unavailable checks as NOT VERIFIED.
6. Record CI failures and known causes as tracked risks; never describe them as successful.
7. Keep changes small and independently reviewable.

## Quality gates

- CI is advisory for continued implementation during early development; it is not a reason to pause unrelated or dependent work when dependency and code correctness can be assessed.
- This policy does not waive security review, data-integrity requirements, acceptance criteria, or release gates.
- A task may only be marked DONE when its own acceptance criteria and required evidence are satisfied. An unverified native build or missing physical-device test must remain explicitly documented.
- Before staging, production deployment, or release, all required CI, security, compatibility, migration, and platform-device gates must pass.

## Evidence vocabulary

- IMPLEMENTED: source/configuration has been committed.
- TYPECHECKED: compiler/type checker completed successfully.
- UNIT-TESTED: named tests completed successfully.
- BUILD-VERIFIED: target platform build completed successfully.
- DEVICE-VERIFIED: behavior exercised on a named physical device/OS version.
- NOT VERIFIED: evidence is unavailable or has not been collected.

Never infer one evidence level from another.

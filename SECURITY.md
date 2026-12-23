# Security policy

## Reporting a problem

If you find a security issue in this repository, such as a committed secret or a vulnerable
dependency, please use GitHub's **Report a vulnerability** button on the Security tab rather
than opening a public issue.

## What this project does

- It holds no credentials. Every API it calls is local, or a public demo API that needs no key.
- Sample people and addresses are made up.
- Request and response logs are printed only when a check fails (`log().ifValidationFails()`)
  or for short learning examples with no secrets in them.
- Dependabot and the dependency-review workflow watch for vulnerable dependencies.

## Supported versions

Only the latest commit on `master` is maintained.

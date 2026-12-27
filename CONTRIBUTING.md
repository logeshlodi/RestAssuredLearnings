# Contributing

This is a personal learning repository, but issues and pull requests are welcome.

## Workflow

1. Create a branch: `git switch -c feature/short-description`.
2. Make the change and run `./mvnw verify`.
3. Open a pull request into `main`. The template lists the checks; CI must pass on Linux,
   Windows and the real json-server job.

## Adding an example

- Put it in the lesson package it belongs to, in a class ending with `Test`.
- Extend `support.LocalApiTest` and call `baseUrl`, so it runs offline. If it must call a real
  public API, put it in `lesson10_live` with `groups = "live"`; a live version of a lesson class
  is named after it (`PutPatchDeleteTest` becomes `PutPatchDeleteLiveTest`), uses an address from
  `support.LiveApis` (a free practice API with no key) and is listed in `suites/live-lessons.xml`.
- Start the class with a Javadoc that says what it teaches and why the technique is used.
- Assert on the result. Print only as a learning aid.
- If the test changes data, use a record no other class changes, so the suite still passes
  against one shared json-server (see `db.json`).
- Add the class to `suites/lessons.xml`, the README lesson table and, if useful, a question to
  `docs/interview-prep.md`.

## Style

- Java naming conventions, 4-space indentation (`.editorconfig`), UTF-8.
- No real names, addresses, credentials or tokens anywhere, including test data and logs.
- One concept per test.

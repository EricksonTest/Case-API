# Implementation reasoning

The original positive test did not assert POST 201, validate the returned id, check GET 200, or compare the retrieved id. A fixed three-second sleep also waited unnecessarily for fast responses and gave poor evidence when retrieval failed.

The improved test checks the write response before using its id, then checks both fields on retrieval. The existing invalid-reference test now posts to `/cases`: `/cases/` is a different route in this fixture and returns 404 before validation.

`helpers/CasePolling.java` makes the GET request itself. The test passes its authenticated request settings, the case id and the time the POST completed. The loop reads as follows:

1. GET `/cases/{id}`.
2. Fail immediately if the status is anything other than 200 or 404.
3. Check that the GET finished before the deadline. If it returned 200 in time, return the response for the test to check its fields.
4. For a 404, sleep for 100 ms and try again, provided time remains.
5. If time runs out, fail with the case id and last response's status, body and correlation id.

The timeout is 3250 ms from the POST response: the three-second service expectation plus a documented 250 ms allowance to observe the result. This is not a strict three-second latency measurement. `System.nanoTime()` measures elapsed time without being affected by changes to the computer's clock; the timeout is converted from milliseconds once. No new GET starts after the deadline and a late 200 does not pass. A final sleep can add up to 100 ms before the failure is reported. The fixture's one-second connect and read timeouts still apply to each request, so an in-flight GET can also finish after the deadline. Request errors and interruptions propagate to the test.

The feature file describes business behaviour and is deliberately not executable. If the suite grew, Serenity `@Step` methods could name creation, waiting for availability and checking the retrieved case. Keep polling in the helper and assertions visible in the test/step layer; Cucumber wiring is outside this exercise.

Next coverage: missing/invalid authentication (401), restricted-case access (403 with neither id nor reference), unknown ids (404), and reference boundaries and malformed/missing/non-string JSON fields (400). Keep each test isolated with the supplied per-test fixture. For CI failures, inspect correlation ids, response evidence, timings and environment differences before adjusting timeouts.

The official allocation is 45 minutes: 5 minutes for briefing, 30 minutes practical work, and 10 minutes review. Within the practical work, the brief suggests 7 minutes reviewing, 18 improving the test and 5 adding a scenario. Fit comments, the helper and Gherkin into those slots; explain any remaining coverage during review. For a first practice attempt, allow approximately 60–90 minutes after setup, then rehearse toward 30 minutes of coding. Dependency downloads and setup checks are preparation, outside the assessment time.

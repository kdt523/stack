# Submission

**Name:** Krushna Datir
**College:** VIT Pune
**Email:** krushna.datir231@vit.edu

## 1. Status

Everything in the README is implemented:

- **Backend:** `MinStack` (plain `long[]` arrays, O(1) push/pop/peek/min/size) and all six endpoints, following the contract exactly: values are strings, it returns 400 `INVALID_VALUE` and 409 `STACK_EMPTY`, and it is safe under concurrent requests.
- **UI:** push with validation (Enter pushes), pop that shows the popped value, and clear. The stack is drawn vertically with the top at the top, TOP and MIN badges, and the size and minimum shown. It has loading, success and error messages, and buttons are disabled when an action isn't possible.

Testing:

- **Tests:** the backend has 18 tests (unit and REST), all passing with `./make.sh test`. I added tests for:
  - the 64-bit extremes;
  - duplicate minimums;
  - growth past the initial capacity;
  - every invalid-input case;
  - the 409s;
  - 400 concurrent pushes.
- **Manual testing:** I probed the API with curl, including malformed JSON, the wrong body shape, a missing body, a missing Content-Type and unknown paths. I also ran the UI against the API.

With more time I would:

- add UI tests (Vitest + React Testing Library);
- shrink the arrays when the stack becomes mostly empty;
- use a per-session stack instead of one shared global stack, if that were a requirement.

## 2. Problems found in the starter code

| # | What was wrong | How you found it | How you fixed it |
|---|----------------|------------------|------------------|
| 1 | `application.properties` set `%dev.quarkus.http.port=8090`, but the Vite proxy (and README) use 8080, so in dev mode the UI could never reach the API. | Compared the ports in `application.properties` with `vite.config.js` and the README. | Removed the dev-only port override. |
| 2 | `PushRequest.value` was an `int`. The contract sends a JSON **string**, and `int` cannot hold 64-bit values. A plain `String` field would also be wrong, because Jackson silently coerces `42` into `"42"`. | Read it against the contract. | Made it a `JsonNode`, required `isTextual()`, then validated and parsed it myself. |
| 3 | `StackState` used `long[]`/`Long`, so values were serialised as JSON **numbers**. That breaks the contract, and JavaScript rounds anything above 2^53 (e.g. 9223372036854775807 becomes 9223372036854775808). | Read it against the contract. | Changed the fields to `String[]`/`String` and convert with `Long.toString`. |
| 4 | `GlobalExceptionMapper` turned **every** exception into 500 `INTERNAL_ERROR`, including 404/405/415 and bad JSON. | Read the code, then confirmed with curl. | Expected errors (`ApiException`) map to 400 `INVALID_VALUE` or 409 `STACK_EMPTY`. Framework errors keep their own status, and malformed JSON becomes 400 `INVALID_VALUE`. Only unexpected errors are 500. |
| 5 | Valid JSON of the wrong shape (body `"42"` or `[]`) returned a 400 with an **empty body**: Quarkus's built-in `MismatchedInputException` mapper takes priority over the generic mapper. | A failing test of my own ("no content-type in response"), then curl. | Added `MismatchedInputMapper` (more specific, so it wins) that returns `INVALID_VALUE`. |
| 6 | The class-level `@Consumes(JSON)` applied to every endpoint, so `POST /pop` without a JSON Content-Type returned **415** instead of popping. | My REST test for pop-on-empty got 415 instead of 409. | Moved `@Consumes` onto `push`, the only endpoint with a body. |
| 7 | `StackResource` had no explicit scope and no synchronisation. Concurrent requests could corrupt the arrays, and `StackState.of` reads size/top/min separately, so it could mix two states. | Read the code against rule 4. | Made it `@ApplicationScoped` and put every operation, including building the response snapshot, in one `synchronized` block. Added a concurrency test. |
| 8 | `api.js` used `Number(input)`. It loses precision above 2^53, accepts `"1e3"`, `" 5"` and `""` (which becomes 0), and sends a number instead of a string. | Read it against the contract. | The UI now sends the raw string, after client-side validation that mirrors the server (regex + `BigInt` range check). |
| 9 | `api.js` always called `res.json()`, so a non-JSON response (API down, proxy error) threw a confusing parse error. Network failures were not handled either. | Read the code. | It now handles network errors and non-JSON responses with clear messages. |
| 10 | `App.jsx` marked `i === 0` as TOP, but `items` is bottom-first, so the **bottom** was labelled TOP. The list was also drawn bottom-first. | Read the code against the contract ("bottom first, top last"). | The UI renders the reversed list and marks index `size - 1` as TOP. |
| 11 | `App.jsx` had no error handling (a failed push was an unhandled promise rejection), no loading state, and no Enter-to-push. | Read the code. | Rewrote the screen (see Design decisions). |

## 3. Design decisions

**Min in O(1):** I used a second array, `mins[i]`, which holds the minimum of `values[0..i]`. `min()` is `mins[size-1]`, and popping restores the previous minimum automatically. Duplicate minimums work with no special case. I rejected the well-known one-stack trick that stores `2*x - min`: it **overflows** for 64-bit values near `Long.MIN_VALUE`/`MAX_VALUE`, which this task explicitly requires. The cost is 2× memory, which is fine here.

**Growth:** both arrays start at 16 and double when full, so push is amortised O(1) (each element is copied O(1) times on average). The new capacity is computed as a `long` and capped, so it cannot overflow `int`. I don't shrink the arrays (kept simple). `clear` swaps in a new `MinStack`, so memory is released.

**Empty stack:** `MinStack` throws `IllegalStateException`, so the class is correct on its own. The resource checks `isEmpty()` inside the same lock and returns 409 `STACK_EMPTY`.

**Concurrency:** there is one shared stack and one `@ApplicationScoped` resource. A `synchronized` block wraps each operation **and** its response snapshot, so each request is atomic: pop's `popped` and `state` always belong together, and two pushes can't overwrite the same slot. A single lock is simple, and every operation is O(1) apart from the O(n) snapshot, so contention is not a concern at this scale. Validation and parsing happen outside the lock.

**Validation:** the value must be a JSON string matching `0|-?[1-9][0-9]*`. That one regex rejects `-0`, `+5`, leading zeros, whitespace, decimals and exponents. `Long.parseLong` then catches out-of-range values. The regex is needed because `parseLong` alone would accept `+5` and `007`. A missing body, missing value, null, non-string value, malformed JSON and wrong-shape JSON all return 400 `INVALID_VALUE`.

**UI consistency:** the UI runs one request at a time. All buttons are disabled while a request is in flight, so fast clicks cannot interleave. The screen is always replaced by the state the **server** returned; it is never updated optimistically. If an operation fails, the UI shows the error and re-reads `GET /api/stack` so the screen still matches the server. The UI validates input with the same rule as the server, using `BigInt` because JavaScript numbers can't hold 64-bit values. It shows the error inline and disables Push for invalid input, but the server remains the authority. Values are kept as strings everywhere in the UI.

## 4. AI usage

- **Tools:** Claude Code (Claude Opus 5.5), in the terminal.
- **Where it helped:**
  - reading the starter code against the README to list the bugs;
  - writing `MinStack`, the resource and the exception mapping;
  - writing the edge-case tests;
  - building the React screen;
  - probing the running API with curl.
- **Where the AI was wrong or incomplete, and how it was noticed:**
  - Its first `GlobalExceptionMapper` assumed that malformed or wrong-shape JSON would reach it as a Jackson exception. In fact, Quarkus wraps parse errors as a 400 `WebApplicationException`, and handles `MismatchedInputException` with its own built-in mapper (an empty 400 body). Caught by the added tests and then by curl; fixed with a status-based branch and a dedicated `MismatchedInputMapper`.
  - It kept the starter's class-level `@Consumes(JSON)`, which made `POST /pop` return 415 for clients that send no JSON Content-Type. Caught by the 409 test.
  - The first fix had a compile error (it used a pattern variable outside its scope). Caught by the build.
- **What I checked myself:**
  - I gave the AI the README and asked it to analyse every file against it before writing any code. I reviewed its list of starter-code bugs and its plan before approving the implementation, and asked it to stick to the README's rules and change only what was needed.
  - When the API wouldn't start on 8080, I found that a local Apache service (`httpd`) was holding the port, so I stopped the service myself from an Administrator shell. After that, the API started on 8080 as the README requires.
  - I watched the end-to-end checks through the real setup (UI proxy → API on 8080):
    - pushing the 64-bit min/max values and a duplicate minimum;
    - peek, min and pop (the minimum went back to `2` after popping `Long.MIN_VALUE`);
    - `"-0"` rejected with 400, and pop on an empty stack returning 409.
  - I made sure I can explain the key decisions: the two-array min tracking, why "2x − min" overflows, why the value is read as `JsonNode` and not `String`, and why one lock covers both the operation and the response snapshot.

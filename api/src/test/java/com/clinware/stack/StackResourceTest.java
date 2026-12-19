package com.clinware.stack;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
class StackResourceTest {

    @BeforeEach
    void clear() {
        given().delete("/api/stack").then().statusCode(200);
    }

    private static void push(String json, int status) {
        given().contentType(ContentType.JSON).body(json)
                .post("/api/stack/push").then().statusCode(status);
    }

    @Test
    void pushThenReadState() {
        push("{\"value\":\"4\"}", 200);
        push("{\"value\":\"9\"}", 200);

        given().get("/api/stack").then()
                .statusCode(200)
                .body("size", is(2));
    }

    @Test
    void stateUsesStringsBottomFirst() {
        push("{\"value\":\"5\"}", 200);
        push("{\"value\":\"2\"}", 200);
        given().contentType(ContentType.JSON).body("{\"value\":\"8\"}")
                .post("/api/stack/push").then()
                .statusCode(200)
                .body("items", contains("5", "2", "8"))
                .body("size", is(3))
                .body("top", is("8"))
                .body("min", is("2"));
    }

    @Test
    void emptyStateHasNulls() {
        given().get("/api/stack").then()
                .statusCode(200)
                .body("items", empty())
                .body("size", is(0))
                .body("top", nullValue())
                .body("min", nullValue());
    }

    @Test
    void extreme64BitValuesRoundTripExactly() {
        push("{\"value\":\"9223372036854775807\"}", 200);
        push("{\"value\":\"-9223372036854775808\"}", 200);
        given().get("/api/stack").then()
                .body("items", contains("9223372036854775807", "-9223372036854775808"))
                .body("min", is("-9223372036854775808"));
        given().post("/api/stack/pop").then()
                .statusCode(200)
                .body("popped", is("-9223372036854775808"))
                .body("state.items", contains("9223372036854775807"))
                .body("state.top", is("9223372036854775807"));
    }

    @Test
    void peekAndMin() {
        push("{\"value\":\"7\"}", 200);
        push("{\"value\":\"42\"}", 200);
        given().get("/api/stack/peek").then().statusCode(200).body("value", is("42"));
        given().get("/api/stack/min").then().statusCode(200).body("value", is("7"));
    }

    @Test
    void emptyStackOperationsReturn409() {
        for (String req : new String[] {"POST /pop", "GET /peek", "GET /min"}) {
            String[] parts = req.split(" ");
            given().request(parts[0], "/api/stack" + parts[1]).then()
                    .statusCode(409)
                    .body("error", is("STACK_EMPTY"));
        }
    }

    @Test
    void clearReturnsEmptyState() {
        push("{\"value\":\"1\"}", 200);
        given().delete("/api/stack").then()
                .statusCode(200)
                .body("items", empty())
                .body("size", is(0))
                .body("top", nullValue());
    }

    @Test
    void invalidValuesAreRejected() {
        String[] bad = {
            "{\"value\":42}", "{\"value\":true}", "{\"value\":null}", "{}", "{\"value\":[\"1\"]}",
            "{\"value\":\"-0\"}", "{\"value\":\"007\"}", "{\"value\":\"+5\"}", "{\"value\":\" 5\"}",
            "{\"value\":\"5 \"}", "{\"value\":\"1.0\"}", "{\"value\":\"1e3\"}", "{\"value\":\"\"}",
            "{\"value\":\"-\"}", "{\"value\":\"abc\"}", "{\"value\":\"9223372036854775808\"}",
            "{\"value\":\"-9223372036854775809\"}", "{\"value\":\"99999999999999999999999\"}",
            "not json", "\"42\"", "[]", "null", "",
        };
        for (String body : bad) {
            given().contentType(ContentType.JSON).body(body)
                    .post("/api/stack/push").then()
                    .statusCode(400)
                    .body("error", is("INVALID_VALUE"));
        }
        given().get("/api/stack").then().body("size", is(0));
    }

    @Test
    void missingBodyIsRejected() {
        given().contentType(ContentType.JSON).post("/api/stack/push").then()
                .statusCode(400)
                .body("error", is("INVALID_VALUE"));
    }

    @Test
    void concurrentPushesAreAllApplied() throws Exception {
        int threads = 8;
        int perThread = 50;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            Future<?>[] futures = new Future<?>[threads];
            for (int t = 0; t < threads; t++) {
                int base = t * perThread;
                futures[t] = pool.submit(() -> {
                    for (int i = 0; i < perThread; i++) {
                        push("{\"value\":\"" + (base + i) + "\"}", 200);
                    }
                });
            }
            for (Future<?> f : futures) {
                f.get();
            }
        } finally {
            pool.shutdown();
        }
        int size = given().get("/api/stack").then().extract().path("size");
        assertEquals(threads * perThread, size);
        given().get("/api/stack/min").then().body("value", is("0"));
    }
}

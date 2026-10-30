package io.raditc.interview.helpers;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.concurrent.TimeUnit;

import static net.serenitybdd.rest.SerenityRest.given;

/** Retries only the temporary 404 allowed by the visibility contract. */
// A class defines related data and methods; an object is an individual instance created from a class.
// Here, class groups the polling settings and methods under the name CasePolling.
// public allows code in other packages, including the test, to use this class.
// final on a class prevents another class from extending it and overriding its behaviour.
public final class CasePolling {
    // This declaration names a setting; the words before its name describe access, ownership and type.
    // private: only code inside CasePolling can read this field directly.
    // static: the field belongs to the class, so no CasePolling object is needed to access it.
    // final: its value cannot be reassigned after it is set; this keeps the polling interval fixed.
    // long: a 64-bit whole-number type, suitable for the time values used by Java's timing methods.
    // 100 fits in an int too; long here keeps the time settings consistent with those methods.
    // POLL_INTERVAL_MILLIS is our chosen name; capitals are the Java convention for constants.
    // = assigns the starting value; the semicolon ends the statement.
    private static final long POLL_INTERVAL_MILLIS = 100;
    // 100 milliseconds is one tenth of a second between unsuccessful checks.
    // The same modifiers make this a private, class-owned constant containing a whole number.
    // long itself has no time unit: the name TIMEOUT_MILLIS tells us the value is in milliseconds.
    // Give the timeout a name so its meaning is visible wherever the helper uses it.
    private static final long TIMEOUT_MILLIS = 3250;
    // 3000 + 250 = 3250 milliseconds in total, measured from completion of the POST.

    // A constructor runs when an object is created with new; its name must match the class name.
    // Constructors have no return type, and () here means this constructor takes no arguments.
    // private prevents callers from writing new CasePolling(); the empty {} has no setup to perform.
    // This helper needs no object because its methods are static and use no per-object data.
    private CasePolling() {}

    // A method is a named block of code that can receive inputs and return a result.
    // public: the test can call this method from another class.
    // static: call CasePolling.waitForCase(...) directly, without creating a CasePolling object.
    // Response: REST Assured's type for an HTTP reply, including its status, headers and body.
    // Response before the method name declares the type of result this method returns on success.
    // waitForCase is our chosen method name; the parentheses declare its three inputs (parameters).
    // RequestSpecification is REST Assured's type for settings such as URL, authentication and timeouts.
    // request is our parameter name for those settings; it receives authenticatedRequest() from the test.
    // String is Java's text type; caseId receives the text identifier of the case we want to retrieve.
    // long postCompletedAt receives the nanoTime value recorded by the test just after the POST finished.
    // Each call has its own parameters and local variables, even though the method is static.
    public static Response waitForCase(RequestSpecification request, String caseId, long postCompletedAt)
            // throws declares that this method can pass an InterruptedException to its caller.
            // That exception can come from sleep if another part of the program interrupts the thread.
            // Declaring it lets the test receive that signal instead of silently continuing to wait.
            throws InterruptedException {
        // long can hold whole numbers up to about 9.22 billion billion; int stops at 2,147,483,647.
        // The converted timeout alone is 3,250,000,000 ns, so an int would be too small here.
        // deadline is a local variable: it exists for this call and stores when we must stop checking.
        // TimeUnit.MILLISECONDS.toNanos(...) converts milliseconds into nanoseconds to match nanoTime.
        // + adds the allowed duration to the POST's timestamp, giving a deadline on the same clock.
        long deadline = postCompletedAt + TimeUnit.MILLISECONDS.toNanos(TIMEOUT_MILLIS);
        // Convert 3250 ms to 3,250,000,000 ns, then add it to get the stopping point.
        // Response is the type; response is our lowercase variable name for one HTTP reply.
        // The type tells Java which operations are available, such as statusCode(), header() and asString().
        // null means the variable currently refers to no response object; no GET has completed yet.
        // Declare it outside the loop so we can still use the last reply in the timeout message below.
        Response response = null;
        // null means no GET has completed yet, which can happen if the deadline has already passed.
        // while repeats its block as long as the condition in parentheses is true.
        // System.nanoTime() is a static method that returns a long from Java's elapsed-time clock.
        // Its starting point is arbitrary; comparing readings lets us time a wait without calendar changes.
        // < means "less than": only start another attempt while the current reading is before the deadline.
        while (System.nanoTime() < deadline) {
            // Enter the loop only while the current timestamp is earlier than the stopping point.
            // given() is an imported Serenity method that starts building an HTTP request.
            // .spec(request) applies the supplied URL, authentication and timeout settings.
            // .get(...) sends a GET; {id} is replaced by caseId, so an id of "abc" requests /cases/abc.
            // The dots chain method calls; = stores the returned Response object in our response variable.
            response = given().spec(request).get("/cases/{id}", caseId);
            // Send one GET and store its response, replacing any response from the previous attempt.
            // int is Java's 32-bit whole-number type; it easily holds small HTTP status numbers like 200.
            // status is our variable name; response.statusCode() reads that number from the reply.
            // Store it once so the following decisions can refer to the clearly named value.
            int status = response.statusCode();
            // status now holds a value such as 200 (found) or 404 (not visible yet).
            // if runs its block only when its condition is true; != means "not equal".
            // && means AND: both comparisons must be true, so this block handles every status except 200/404.
            // This prevents retries from hiding errors such as 401 (unauthorised) or 500 (server failure).
            if (status != 200 && status != 404) {
                // != means "not equal"; && requires both checks to be true, excluding 200 and 404.
                // new constructs an AssertionError object; its constructor receives the failure message.
                // AssertionError is a Java failure type that JUnit reports as a failed test.
                // throw stops normal execution and passes the failure to the caller instead of retrying.
                // describe(response) is our method below; it returns details to append with +.
                throw new AssertionError("Unexpected response: " + describe(response));
                // Join the explanation to the status, correlation id and body from describe(response).
            // End the unexpected-status check; only 200 or 404 can reach the next statement.
            }
            // The GET took time, so check again before accepting a successful reply.
            // >= means "greater than or equal to"; break immediately exits the nearest loop.
            if (System.nanoTime() >= deadline) break;
            // >= means "at or after"; break leaves the loop and reaches the timeout failure below.
            // == compares values; return ends the method and gives this Response object back to the test.
            // The earlier time check means only a 200 received within the allowed time reaches this return.
            if (status == 200) return response;
            // == checks equality; return gives the response to the test for its id and reference checks.
            // Thread is a Java class; sleep is its static method, called directly on the class name.
            // sleep pauses the current thread, which is the part of the program running this test.
            // It accepts milliseconds; only a 404 reaches this pause, keeping repeated GETs spaced apart.
            Thread.sleep(POLL_INTERVAL_MILLIS);
            // Pause for 100 ms, then check the deadline again before sending another GET.
        // End this attempt; the while condition decides whether there is time for another one.
        }
        // Reaching here means the loop ended without returning a case in time, so fail the test.
        // new AssertionError(...) creates the failure; throw sends it to the caller.
        // + joins text and values into one message containing the case id and time limit.
        throw new AssertionError("Case " + caseId + " was not visible within " + TIMEOUT_MILLIS
                // response == null checks whether we have a reply object to describe.
                // condition ? first : second is Java's short if/else expression: choose one of two values.
                // Choose "no GET sent" for null; otherwise call describe(response) for the last reply.
                + " ms. Last response: " + (response == null ? "no GET sent" : describe(response)));
        // The ?: expression chooses "no GET sent" for null; otherwise it calls describe(response).
    // End the method that waits for the case.
    }

    // private: this formatting method is an internal detail, called only by code inside CasePolling.
    // static: it needs only the supplied response, so no CasePolling object is needed to call it.
    // String: the method returns text; describe is our chosen name for the method.
    // Response response: the first word declares the input's type; the second gives that input its name.
    // Both failure paths call this method so their diagnostic messages contain the same useful details.
    private static String describe(Response response) {
        // return gives the completed String back to whichever failure message called describe(...).
        // Starting with quoted text makes + join the following status number into that text.
        return "status=" + response.statusCode()
                // + joins the label and numeric status into text, such as "status=404".
                // header(...) reads a named HTTP response header; this one identifies the request for logs.
                + ", correlationId=" + response.header("X-Correlation-Id")
                // Append the header value, or "null" if the API did not supply that header.
                // asString() reads the response body as text, including any error explanation from the API.
                + ", body=" + response.asString();
        // Append the body as text and return the complete diagnostic message.
    // End the method that formats response details.
    }
// End the CasePolling helper class.
}

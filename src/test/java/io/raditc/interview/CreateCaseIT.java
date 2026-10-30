package io.raditc.interview;
import io.raditc.interview.support.ApiFixture;
import io.raditc.interview.helpers.CasePolling;
import io.restassured.response.Response;
import io.restassured.http.ContentType;
import java.util.Map;
import net.serenitybdd.junit5.SerenityJUnit5Extension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static net.serenitybdd.rest.SerenityRest.given;
import static org.hamcrest.Matchers.*;

/** Creation, eventual retrieval and invalid-reference coverage. */
@ExtendWith(SerenityJUnit5Extension.class)
class CreateCaseIT extends ApiFixture {
 @Test void createsCase() throws Exception {
  Response created = given()
                     .spec(authenticatedRequest())
                     .contentType("application/json")
                     .body(Map.of("reference", "TEST-123")).post("/cases");

  long postCompletedAt = System.nanoTime();
  // Validate creation before using the id to keep failures easy to diagnose.
  created.then().statusCode(201)
          .body("id", instanceOf(String.class))
          .body("id", not(blankOrNullString()))
          .body("reference", equalTo("TEST-123"));
  String id = created.jsonPath().getString("id");

  // Retry only temporary absence; compare both fields to identify the created case.
  Response retrieved = CasePolling.waitForCase(authenticatedRequest(), id, postCompletedAt);
  retrieved.then().statusCode(200)
          .body("id", equalTo(id))
          .body("reference", equalTo("TEST-123"));
 }


 @Test void invalidReference() {

  String invalidReference = "INVALID";

  // Use the creation route so the result tests validation, not routing.
  given()
          .spec(authenticatedRequest())
          .contentType(ContentType.JSON)
          .body(Map.of("reference", invalidReference))
          .when().post("/cases")
          .then().statusCode(400);
 }

 }

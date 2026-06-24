package com.chitkara.bfhl;

import com.chitkara.bfhl.dto.BfhlRequest;
import com.chitkara.bfhl.dto.BfhlResponse;
import com.chitkara.bfhl.service.BfhlService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration + Unit tests for the BFHL API.
 *
 * Covers:
 *  - Example A / B / C from the problem statement
 *  - Edge cases: empty input, numbers only, alphabets only, specials only
 *  - concat_string alternating-caps logic
 *  - Validation: missing data field, malformed JSON
 *  - HTTP layer: correct status codes and response shape
 */
@SpringBootTest
@AutoConfigureMockMvc
class BfhlApiApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BfhlService bfhlService;

    @Autowired
    private ObjectMapper objectMapper;

    // ═══════════════════════════════════════════════════════════════════════════
    //  SERVICE LAYER TESTS
    // ═══════════════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("Example A: mixed input → correct categorisation")
    void testExampleA() {
        BfhlRequest req = new BfhlRequest(Arrays.asList("a", "1", "334", "4", "R", "$"));
        BfhlResponse res = bfhlService.processData(req);

        assertThat(res.isSuccess()).isTrue();
        assertThat(res.getOddNumbers()).containsExactly("1");
        assertThat(res.getEvenNumbers()).containsExactly("334", "4");
        assertThat(res.getAlphabets()).containsExactly("A", "R");
        assertThat(res.getSpecialCharacters()).containsExactly("$");
        assertThat(res.getSum()).isEqualTo("339");
        // chars in order: a, R → reversed: R, a → alternating caps: Ra
        assertThat(res.getConcatString()).isEqualTo("Ra");
    }

    @Test
    @DisplayName("Example B: multiple specials and mixed types")
    void testExampleB() {
        BfhlRequest req = new BfhlRequest(
                Arrays.asList("2", "a", "y", "4", "&", "-", "*", "5", "92", "b"));
        BfhlResponse res = bfhlService.processData(req);

        assertThat(res.isSuccess()).isTrue();
        assertThat(res.getOddNumbers()).containsExactly("5");
        assertThat(res.getEvenNumbers()).containsExactly("2", "4", "92");
        assertThat(res.getAlphabets()).containsExactly("A", "Y", "B");
        assertThat(res.getSpecialCharacters()).containsExactly("&", "-", "*");
        assertThat(res.getSum()).isEqualTo("103");
        // chars in order: a, y, b → reversed: b, y, a → alternating: ByA
        assertThat(res.getConcatString()).isEqualTo("ByA");
    }

    @Test
    @DisplayName("Example C: multi-char alphabetic tokens only")
    void testExampleC() {
        BfhlRequest req = new BfhlRequest(Arrays.asList("A", "ABCD", "DOE"));
        BfhlResponse res = bfhlService.processData(req);

        assertThat(res.isSuccess()).isTrue();
        assertThat(res.getOddNumbers()).isEmpty();
        assertThat(res.getEvenNumbers()).isEmpty();
        assertThat(res.getAlphabets()).containsExactly("A", "ABCD", "DOE");
        assertThat(res.getSpecialCharacters()).isEmpty();
        assertThat(res.getSum()).isEqualTo("0");
        // chars in order: A, A,B,C,D, D,O,E → [A,A,B,C,D,D,O,E]
        // reversed: [E,O,D,D,C,B,A,A]
        // alternating: E(upper),o(lower),D(upper),d(lower),C(upper),b(lower),A(upper),a(lower) → EoDdCbAa
        assertThat(res.getConcatString()).isEqualTo("EoDdCbAa");
    }

    @Test
    @DisplayName("Empty data array → all lists empty, sum zero, concat empty")
    void testEmptyInput() {
        BfhlRequest req = new BfhlRequest(Collections.emptyList());
        BfhlResponse res = bfhlService.processData(req);

        assertThat(res.isSuccess()).isTrue();
        assertThat(res.getOddNumbers()).isEmpty();
        assertThat(res.getEvenNumbers()).isEmpty();
        assertThat(res.getAlphabets()).isEmpty();
        assertThat(res.getSpecialCharacters()).isEmpty();
        assertThat(res.getSum()).isEqualTo("0");
        assertThat(res.getConcatString()).isEmpty();
    }

    @Test
    @DisplayName("Numbers only → even and odd split, no alphabets or specials")
    void testNumbersOnly() {
        BfhlRequest req = new BfhlRequest(Arrays.asList("3", "6", "9", "10"));
        BfhlResponse res = bfhlService.processData(req);

        assertThat(res.getEvenNumbers()).containsExactly("6", "10");
        assertThat(res.getOddNumbers()).containsExactly("3", "9");
        assertThat(res.getAlphabets()).isEmpty();
        assertThat(res.getSpecialCharacters()).isEmpty();
        assertThat(res.getSum()).isEqualTo("28");
        assertThat(res.getConcatString()).isEmpty();
    }

    @Test
    @DisplayName("Special characters only → specials list populated, rest empty")
    void testSpecialCharsOnly() {
        BfhlRequest req = new BfhlRequest(Arrays.asList("@", "#", "!"));
        BfhlResponse res = bfhlService.processData(req);

        assertThat(res.getSpecialCharacters()).containsExactly("@", "#", "!");
        assertThat(res.getAlphabets()).isEmpty();
        assertThat(res.getOddNumbers()).isEmpty();
        assertThat(res.getEvenNumbers()).isEmpty();
        assertThat(res.getSum()).isEqualTo("0");
        assertThat(res.getConcatString()).isEmpty();
    }

    @Test
    @DisplayName("Single alphabet → concat_string is its uppercase")
    void testSingleAlphabet() {
        BfhlRequest req = new BfhlRequest(List.of("z"));
        BfhlResponse res = bfhlService.processData(req);

        assertThat(res.getAlphabets()).containsExactly("Z");
        assertThat(res.getConcatString()).isEqualTo("Z");
    }

    @Test
    @DisplayName("user_id format: lowercase full name with underscores and dob appended")
    void testUserIdFormat() {
        BfhlRequest req = new BfhlRequest(List.of("1"));
        BfhlResponse res = bfhlService.processData(req);

        // user_id must match pattern: word_word_ddmmyyyy (all lowercase)
        assertThat(res.getUserId()).matches("[a-z]+(_[a-z]+)*_\\d{8}");
    }

    @Test
    @DisplayName("Numbers returned as strings in response")
    void testNumbersReturnedAsStrings() {
        BfhlRequest req = new BfhlRequest(Arrays.asList("7", "8"));
        BfhlResponse res = bfhlService.processData(req);

        // sum must be a String
        assertThat(res.getSum()).isInstanceOf(String.class).isEqualTo("15");
        // odd/even lists contain strings
        assertThat(res.getOddNumbers()).containsExactly("7");
        assertThat(res.getEvenNumbers()).containsExactly("8");
    }

    @Test
    @DisplayName("Large numbers handled correctly")
    void testLargeNumbers() {
        BfhlRequest req = new BfhlRequest(Arrays.asList("1000", "2000", "3001"));
        BfhlResponse res = bfhlService.processData(req);

        assertThat(res.getEvenNumbers()).containsExactly("1000", "2000");
        assertThat(res.getOddNumbers()).containsExactly("3001");
        assertThat(res.getSum()).isEqualTo("6001");
    }

    @Test
    @DisplayName("Alphabets are uppercased in response")
    void testAlphabetsUppercased() {
        BfhlRequest req = new BfhlRequest(Arrays.asList("hello", "World", "Z"));
        BfhlResponse res = bfhlService.processData(req);

        assertThat(res.getAlphabets()).containsExactly("HELLO", "WORLD", "Z");
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  CONTROLLER / HTTP LAYER TESTS
    // ═══════════════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("POST /bfhl → 200 OK with is_success true")
    void testEndpointReturns200() throws Exception {
        String body = """
                {
                  "data": ["a", "1", "334", "4", "R", "$"]
                }
                """;

        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_success").value(true))
                .andExpect(jsonPath("$.odd_numbers[0]").value("1"))
                .andExpect(jsonPath("$.even_numbers[0]").value("334"))
                .andExpect(jsonPath("$.sum").value("339"))
                .andExpect(jsonPath("$.concat_string").value("Ra"));
    }

    @Test
    @DisplayName("POST /bfhl with missing 'data' field → 400 Bad Request")
    void testMissingDataField() throws Exception {
        String body = "{}";

        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.is_success").value(false));
    }

    @Test
    @DisplayName("POST /bfhl with malformed JSON → 400 Bad Request")
    void testMalformedJson() throws Exception {
        String body = "{ invalid json }";

        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.is_success").value(false));
    }

    @Test
    @DisplayName("POST /bfhl Example C → correct concat_string EoDdCbAa")
    void testEndpointExampleC() throws Exception {
        String body = """
                {
                  "data": ["A", "ABCD", "DOE"]
                }
                """;

        mockMvc.perform(post("/bfhl")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.concat_string").value("EoDdCbAa"))
                .andExpect(jsonPath("$.sum").value("0"))
                .andExpect(jsonPath("$.odd_numbers").isEmpty())
                .andExpect(jsonPath("$.even_numbers").isEmpty());
    }
}

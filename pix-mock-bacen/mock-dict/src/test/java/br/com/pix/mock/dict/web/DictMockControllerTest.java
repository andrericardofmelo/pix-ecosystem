package br.com.pix.mock.dict.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DictMockController.class)
class DictMockControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registerAndLookupKey() throws Exception {
        String cpfKey = "52998224725";
        mockMvc.perform(put("/api/v2/entries/{key}", cpfKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"accountNumber":"1","branch":"1","ispb":"123","ownerName":"A","ownerTaxId":"1"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.key").value(cpfKey));

        mockMvc.perform(get("/api/v2/entries/{key}", cpfKey))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ispb").value("123"));
    }

    @Test
    void lookupMissingReturns404() throws Exception {
        mockMvc.perform(get("/api/v2/entries/not-found-key"))
                .andExpect(status().isNotFound());
    }
}
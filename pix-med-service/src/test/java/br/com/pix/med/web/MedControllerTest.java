package br.com.pix.med.web;

import br.com.pix.med.domain.MedCase;
import br.com.pix.med.domain.MedStatus;
import br.com.pix.med.service.MedWorkflowService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MedController.class)
class MedControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MedWorkflowService workflowService;

    @Test
    void openMedReturnsCase() throws Exception {
        MedCase med = new MedCase();
        med.setId("med-1");
        med.setStatus(MedStatus.BLOCKED);
        when(workflowService.open(any(), any(), any(), any())).thenReturn(med);

        mockMvc.perform(post("/api/med")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "rootEndToEndId": "E2E1",
                                  "ispb": "12345678",
                                  "account": "1",
                                  "amount": 50.00
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("med-1"))
                .andExpect(jsonPath("$.status").value("BLOCKED"));
    }

    @Test
    void refundMedDelegatesToService() throws Exception {
        MedCase med = new MedCase();
        med.setId("med-1");
        med.setStatus(MedStatus.CLOSED);
        when(workflowService.closeWithRefund(eq("med-1"), any(), any())).thenReturn(med);

        mockMvc.perform(post("/api/med/med-1/refund")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"ispb": "12345678", "account": "1"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));
    }
}
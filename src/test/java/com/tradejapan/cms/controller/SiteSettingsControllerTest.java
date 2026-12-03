package com.tradejapan.cms.controller;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SiteSettingsControllerTest {

    @Test
    void returnsPublicSettingsAndSupportedCurrencies() throws Exception {
        SiteSettingsController controller = new SiteSettingsController();
        ReflectionTestUtils.setField(controller, "whatsappNumber", "819012345678");
        ReflectionTestUtils.setField(controller, "jpyRate", 152.0);
        ReflectionTestUtils.setField(controller, "eurRate", 0.92);
        ReflectionTestUtils.setField(controller, "gbpRate", 0.79);
        ReflectionTestUtils.setField(controller, "audRate", 1.54);
        ReflectionTestUtils.setField(controller, "cadRate", 1.39);
        ReflectionTestUtils.setField(controller, "lkrRate", 295.0);

        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        mockMvc.perform(get("/api/settings/public"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.whatsappNumber").value("819012345678"))
                .andExpect(jsonPath("$.currencies.USD.rate").value(1.0))
                .andExpect(jsonPath("$.currencies.JPY.symbol").value("¥"))
                .andExpect(jsonPath("$.currencies.LKR.rate").value(295.0));

        mockMvc.perform(get("/api/settings/currencies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.EUR.symbol").value("€"))
                .andExpect(jsonPath("$.GBP.rate").value(0.79));
    }
}

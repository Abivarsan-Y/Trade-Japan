package com.tradejapan.cms.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/** Website settings that public pages need (WhatsApp number and reference currency rates). */
@RestController
@RequestMapping("/api/settings")
public class SiteSettingsController {

    @Value("${app.whatsapp-number:}")
    private String whatsappNumber;

    @Value("${app.currency.jpy:152.0}")
    private double jpyRate;

    @Value("${app.currency.eur:0.92}")
    private double eurRate;

    @Value("${app.currency.gbp:0.79}")
    private double gbpRate;

    @Value("${app.currency.aud:1.54}")
    private double audRate;

    @Value("${app.currency.cad:1.39}")
    private double cadRate;

    @Value("${app.currency.lkr:295.0}")
    private double lkrRate;

    /** Public site settings: WhatsApp number + reference currency conversion rates from USD. */
    @GetMapping("/public")
    public Map<String, Object> publicSettings() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("whatsappNumber", whatsappNumber == null ? "" : whatsappNumber.trim());
        out.put("currencies", buildCurrencies());
        return out;
    }

    @GetMapping("/currencies")
    public Map<String, Map<String, Object>> currencies() {
        return buildCurrencies();
    }

    private Map<String, Map<String, Object>> buildCurrencies() {
        Map<String, Map<String, Object>> map = new LinkedHashMap<>();
        map.put("USD", currency("$", 1.0, "US Dollar"));
        map.put("JPY", currency("¥", jpyRate, "Japanese Yen"));
        map.put("EUR", currency("€", eurRate, "Euro"));
        map.put("GBP", currency("£", gbpRate, "British Pound"));
        map.put("AUD", currency("A$", audRate, "Australian Dollar"));
        map.put("CAD", currency("C$", cadRate, "Canadian Dollar"));
        map.put("LKR", currency("Rs ", lkrRate, "Sri Lankan Rupee"));
        return map;
    }

    private Map<String, Object> currency(String symbol, double rate, String label) {
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("symbol", symbol);
        entry.put("rate", rate);
        entry.put("label", label);
        return entry;
    }
}

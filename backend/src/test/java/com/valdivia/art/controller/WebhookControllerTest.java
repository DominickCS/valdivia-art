package com.valdivia.art.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

// The inline property outranks the STRIPE_WEBHOOK_SECRET env var CI sets, so this only passes when the
// controller reads the stripe.webhook-secret key that application.yaml defines.
@SpringBootTest(properties = "stripe.webhook-secret=" + WebhookControllerTest.SECRET)
@AutoConfigureMockMvc
class WebhookControllerTest {

	static final String SECRET = "whsec_from_application_yaml";

	@Autowired
	private MockMvc mockMvc;

	@Test
	void acceptsEventSignedWithConfiguredSecret() throws Exception {
		String payload = """
				{"id":"evt_test","object":"event","type":"customer.created","data":{"object":{}}}""";

		mockMvc.perform(post("/api/webhook")
				.contentType(MediaType.APPLICATION_JSON)
				.header("Stripe-Signature", sign(payload, SECRET))
				.content(payload))
				.andExpect(status().isOk());
	}

	private static String sign(String payload, String secret) throws Exception {
		long timestamp = System.currentTimeMillis() / 1000;
		Mac mac = Mac.getInstance("HmacSHA256");
		mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
		byte[] digest = mac.doFinal((timestamp + "." + payload).getBytes(StandardCharsets.UTF_8));
		return "t=" + timestamp + ",v1=" + HexFormat.of().formatHex(digest);
	}
}

package com.sesame.produits;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class ProduitControllerTests {

	@Test
	void huitTestsDuTp(@Autowired WebApplicationContext context) throws Exception {
		MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();

		mvc.perform(get("/api/produits")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(3));
		mvc.perform(get("/api/produits?nom=Sty")).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].nom").value("Stylo"));
		mvc.perform(get("/api/produits/1")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
		mvc.perform(get("/api/produits/99")).andExpect(status().isNotFound());
		mvc.perform(post("/api/produits").contentType(MediaType.APPLICATION_JSON)
				.content("{\"nom\":\"Gomme\",\"prix\":0.8,\"stock\":200}"))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(4));
		mvc.perform(post("/api/produits").contentType(MediaType.APPLICATION_JSON)
				.content("{\"nom\":\"\",\"prix\":-5,\"stock\":10}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.nom").value("Le nom est obligatoire"))
				.andExpect(jsonPath("$.prix").value("Le prix doit etre positif"));
		mvc.perform(put("/api/produits/4").contentType(MediaType.APPLICATION_JSON)
				.content("{\"nom\":\"Gomme blanche\",\"prix\":1.0,\"stock\":150}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.nom").value("Gomme blanche"));
		mvc.perform(delete("/api/produits/4")).andExpect(status().isNoContent());
	}
}

package com.example.employee.media;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class MediaApiTest {

    @Autowired MockMvc mvc;

    private static final String BODY = """
            {"fileName":"photo.png","contentType":"image/png","size":1024,"url":"https://example.com/photo.png"}
            """;

    @Test
    void crudFlow() throws Exception {
        String json = mvc.perform(post("/api/v1/media").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.createdAt").exists())
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(json, "$.id");

        mvc.perform(get("/api/v1/media?page=0&size=5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
        mvc.perform(get("/api/v1/media/" + id)).andExpect(status().isOk());
        mvc.perform(put("/api/v1/media/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("photo.png\",", "new.png\",")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").value("new.png"));
        mvc.perform(delete("/api/v1/media/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/media/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidInput() throws Exception {
        mvc.perform(post("/api/v1/media").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.fileName").exists());
        mvc.perform(get("/api/v1/media?sort=wrong")).andExpect(status().isBadRequest());
    }

    @Test
    void uploadAndDownload() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "note.txt", "text/plain", "hello".getBytes());
        String json = mvc.perform(multipart("/api/v1/media/upload").file(file))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.size").value(5))
                .andReturn().getResponse().getContentAsString();
        String url = JsonPath.read(json, "$.url");
        Number id = JsonPath.read(json, "$.id");

        mvc.perform(get(url)).andExpect(status().isOk()).andExpect(content().string("hello"));
        mvc.perform(delete("/api/v1/media/" + id)).andExpect(status().isNoContent());
        mvc.perform(get(url)).andExpect(status().isNotFound());
    }
}

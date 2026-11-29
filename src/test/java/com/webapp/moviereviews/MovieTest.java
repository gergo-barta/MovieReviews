package com.webapp.moviereviews;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class MovieTest {

    private static final String AVENGERS_ENDGAME_JSON =
            """
                    {
                      "title": "Avengers: Endgame",
                      "releaseYear": 2019,
                      "rating": 8.7,
                     "actors": ["Robert Downey Jr.", "Chris Evans", "Mark Ruffalo"]
                    }
                    """;

    @Autowired
    private MockMvc mvc;

    @Test
    void createMovie() throws Exception {
        mvc.perform(post("/api/movies").contentType(MediaType.APPLICATION_JSON).content(AVENGERS_ENDGAME_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Avengers: Endgame"))
                .andExpect(jsonPath("$.releaseYear").value(2019))
                .andExpect(jsonPath("$.rating").value(8.7))
                .andExpect(jsonPath("$.actors[0]").value("Robert Downey Jr."));
    }

    @Test
    void getMovieById() throws Exception {
        long id = createAvengers();

        mvc.perform(get("/api/movies/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Avengers: Endgame"));
    }

    @Test
    void deleteMovie() throws Exception {
        long id = createAvengers();

        mvc.perform(delete("/api/movies/" + id)).andExpect(status().isNoContent());

        mvc.perform(get("/api/movies/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void ratingAboveTenIsRejected() throws Exception {
        String invalid = AVENGERS_ENDGAME_JSON.replace("8.7", "11");

        mvc.perform(post("/api/movies").contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest());
    }

    @Test
    void futureYearIsRejected() throws Exception {
        String future = AVENGERS_ENDGAME_JSON.replace("2019", "3000");

        mvc.perform(post("/api/movies").contentType(MediaType.APPLICATION_JSON).content(future))
                .andExpect(status().isBadRequest());
    }

    @Test
    void filterMoviesByMinRating() throws Exception {
        createAvengers();
        String lowRated = AVENGERS_ENDGAME_JSON.replace("8.4", "3.0");
        mvc.perform(post("/api/movies").contentType(MediaType.APPLICATION_JSON).content(lowRated));

        mvc.perform(get("/api/movies").param("minRating", "8.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].rating", everyItem(greaterThanOrEqualTo(8.0))));
    }

    private long createAvengers() throws Exception {
        String response = mvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON).content(AVENGERS_ENDGAME_JSON))
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(response, "$.id")).longValue();
    }
}

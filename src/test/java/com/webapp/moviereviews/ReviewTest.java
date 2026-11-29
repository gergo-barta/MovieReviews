package com.webapp.moviereviews;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
public class ReviewTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void createReview() throws Exception {
        long movieId = saveMovie();

        mvc.perform(post("/api/reviews").contentType(MediaType.APPLICATION_JSON)
                        .content(reviewJson(movieId, "Great movie!")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reviewId").isNumber())
                .andExpect(jsonPath("$.movieId").value(movieId))
                .andExpect(jsonPath("$.authorName").value("Alice"))
                .andExpect(jsonPath("$.text").value("Great movie!"));
    }

    @Test
    void getReviewById() throws Exception {
        long movieId = saveMovie();
        long reviewId = saveReview(movieId, "Great movie!");

        mvc.perform(get("/api/reviews/" + reviewId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Great movie!"));
    }

    @Test
    void listReviewsOfMovie() throws Exception {
        long movieId = saveMovie();
        saveReview(movieId, "First review");
        saveReview(movieId, "Second review");

        mvc.perform(get("/api/movies/" + movieId + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void tooLongReviewIsRejected() throws Exception {
        long movieId = saveMovie();
        String tooLong = "x".repeat(1001);

        mvc.perform(post("/api/reviews").contentType(MediaType.APPLICATION_JSON)
                        .content(reviewJson(movieId, tooLong)))
                .andExpect(status().isBadRequest());
    }

    private long saveMovie() throws Exception {
        String movieJson =
                """
                        {"title": "Inception", "releaseYear": 2010, "rating": 8.8, "actors": ["Leonardo DiCaprio"]}
                        """;
        String response = mvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON).content(movieJson))
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(response, "$.id")).longValue();
    }

    @Test
    void listAllReviews() throws Exception {
        saveReview(saveMovie(), "Great movie!");

        mvc.perform(get("/api/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(1)));
    }

    @Test
    void filterReviewsByMovie() throws Exception {
        long movieId = saveMovie();
        saveReview(movieId, "Only review");
        saveReview(saveMovie(), "Review of another movie");

        mvc.perform(get("/api/reviews").param("movieId", String.valueOf(movieId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].text").value("Only review"));
    }

    @Test
    void updateReview() throws Exception {
        long movieId = saveMovie();
        long reviewId = saveReview(movieId, "Great movie!");

        mvc.perform(put("/api/reviews/" + reviewId).contentType(MediaType.APPLICATION_JSON)
                        .content(reviewJson(movieId, "Even better the second time")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Even better the second time"));
    }

    @Test
    void movingReviewToAnotherMovieIsRejected() throws Exception {
        long reviewId = saveReview(saveMovie(), "Great movie!");
        long otherMovieId = saveMovie();

        mvc.perform(put("/api/reviews/" + reviewId).contentType(MediaType.APPLICATION_JSON)
                        .content(reviewJson(otherMovieId, "Great movie!")))
                .andExpect(status().isBadRequest());
    }

    private long saveReview(long movieId, String text) throws Exception {
        String response = mvc.perform(post("/api/reviews")
                        .contentType(MediaType.APPLICATION_JSON).content(reviewJson(movieId, text)))
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(response, "$.reviewId")).longValue();
    }

    private static String reviewJson(long movieId, String text) {
        String template =
                """
                        {"movieId": %d, "authorName": "Alice", "text": "%s"}
                        """;
        return template.formatted(movieId, text);
    }
}

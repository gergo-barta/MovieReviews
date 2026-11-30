package com.webapp.moviereviews.dto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.webapp.moviereviews.entity.Movie;
import com.webapp.moviereviews.entity.Review;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class DtoTest {

  private static ValidatorFactory factory;
  private static Validator validator;

  @BeforeAll
  static void setUpValidator() {
    factory = Validation.buildDefaultValidatorFactory();
    validator = factory.getValidator();
  }

  @AfterAll
  static void closeValidator() {
    factory.close();
  }

  @Test
  void movieResponseCopiesAllFields() {
    MovieResponse response = MovieResponse.from(movie());

    assertThat(response)
        .isEqualTo(new MovieResponse(1L, "Inception", 2010, 8.8, List.of("Leonardo DiCaprio")));
  }

  @Test
  void movieResponseActorsAreAnUnmodifiableCopy() {
    Movie movie = movie();
    MovieResponse response = MovieResponse.from(movie);

    movie.getActors().add("Tom Hardy");

    assertThat(response.actors()).containsExactly("Leonardo DiCaprio");
    assertThatThrownBy(() -> response.actors().add("Tom Hardy"))
        .isInstanceOf(UnsupportedOperationException.class);
  }

  @Test
  void reviewResponseTakesMovieIdFromMovie() {
    Review review = new Review();
    review.setReviewId(10L);
    review.setMovie(movie());
    review.setAuthorName("Alice");
    review.setText("Great movie!");

    assertThat(ReviewResponse.from(review))
        .isEqualTo(new ReviewResponse(10L, 1L, "Alice", "Great movie!"));
  }

  @Test
  void validMovieRequestHasNoViolations() {
    MovieRequest request = new MovieRequest("Inception", 2010, 8.8, List.of("Leonardo DiCaprio"));

    assertThat(validator.validate(request)).isEmpty();
  }

  @Test
  void movieRequestRatingBoundsAreInclusive() {
    assertThat(validator.validate(new MovieRequest("A", 2010, 0.0, List.of()))).isEmpty();
    assertThat(validator.validate(new MovieRequest("A", 2010, 10.0, List.of()))).isEmpty();
  }

  @Test
  void movieRequestRatingOutOfRangeIsInvalid() {
    assertThat(violatedFields(new MovieRequest("A", 2010, 10.1, List.of())))
        .containsExactly("rating");
    assertThat(violatedFields(new MovieRequest("A", 2010, -0.1, List.of())))
        .containsExactly("rating");
  }

  @Test
  void movieRequestMissingFieldsAreInvalid() {
    assertThat(violatedFields(new MovieRequest(" ", null, null, null)))
        .containsExactlyInAnyOrder("title", "releaseYear", "rating", "actors");
  }

  @Test
  void validReviewRequestHasNoViolations() {
    assertThat(validator.validate(new ReviewRequest(1L, "Alice", "Great movie!"))).isEmpty();
  }

  @Test
  void reviewRequestTextOf600CharsIsValid() {
    assertThat(validator.validate(new ReviewRequest(1L, "Alice", "x".repeat(600)))).isEmpty();
  }

  @Test
  void reviewRequestTextOver600CharsIsInvalid() {
    assertThat(violatedFields(new ReviewRequest(1L, "Alice", "x".repeat(601))))
        .containsExactly("text");
  }

  @Test
  void reviewRequestMissingFieldsAreInvalid() {
    assertThat(violatedFields(new ReviewRequest(null, "", " ")))
        .containsExactlyInAnyOrder("movieId", "authorName", "text");
  }

  private static <T> List<String> violatedFields(T request) {
    Set<ConstraintViolation<T>> violations = validator.validate(request);
    return violations.stream().map(v -> v.getPropertyPath().toString()).toList();
  }

  private static Movie movie() {
    Movie movie = new Movie();
    movie.setId(1L);
    movie.setTitle("Inception");
    movie.setReleaseYear(2010);
    movie.setRating(8.8);
    movie.setActors(new ArrayList<>(List.of("Leonardo DiCaprio")));
    return movie;
  }
}

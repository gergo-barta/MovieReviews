package com.webapp.moviereviews.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.webapp.moviereviews.dto.MovieRequest;
import com.webapp.moviereviews.dto.MovieResponse;
import com.webapp.moviereviews.entity.Movie;
import com.webapp.moviereviews.exception.ResourceNotFoundException;
import com.webapp.moviereviews.repo.MovieRepository;
import com.webapp.moviereviews.repo.ReviewRepository;
import java.time.Year;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

  @Mock
  private MovieRepository movieRepository;

  @Mock
  private ReviewRepository reviewRepository;

  private MovieService movieService;

  @BeforeEach
  void setUp() {
    movieService = new MovieService(movieRepository, reviewRepository);
  }

  @Test
  void findAllWithoutMinRatingReturnsEveryMovie() {
    when(movieRepository.findAll()).thenReturn(List.of(movie(1L, 8.8), movie(2L, 3.0)));

    List<MovieResponse> result = movieService.findAll(null);

    assertThat(result).extracting(MovieResponse::id).containsExactly(1L, 2L);
    verify(movieRepository, never()).findByRatingGreaterThanEqual(any());
  }

  @Test
  void findAllWithMinRatingUsesFilteredQuery() {
    when(movieRepository.findByRatingGreaterThanEqual(8.0)).thenReturn(List.of(movie(1L, 8.8)));

    List<MovieResponse> result = movieService.findAll(8.0);

    assertThat(result).extracting(MovieResponse::rating).containsExactly(8.8);
    verify(movieRepository, never()).findAll();
  }

  @Test
  void findByIdReturnsMovie() {
    when(movieRepository.findById(1L)).thenReturn(Optional.of(movie(1L, 8.8)));

    MovieResponse result = movieService.findById(1L);

    assertThat(result.id()).isEqualTo(1L);
    assertThat(result.title()).isEqualTo("Inception");
  }

  @Test
  void findByIdThrowsWhenMovieIsMissing() {
    when(movieRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> movieService.findById(99L))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("Movie 99 not found");
  }

  @Test
  void createCopiesRequestDataAndSaves() {
    when(movieRepository.save(any(Movie.class))).thenAnswer(invocation -> {
      Movie saved = invocation.getArgument(0);
      saved.setId(5L);
      return saved;
    });

    MovieResponse result = movieService.create(request(2010));

    assertThat(result)
        .isEqualTo(new MovieResponse(5L, "Inception", 2010, 8.8, List.of("Leonardo DiCaprio")));
  }

  @Test
  void createAcceptsCurrentYear() {
    when(movieRepository.save(any(Movie.class))).thenAnswer(invocation -> {
      Movie saved = invocation.getArgument(0);
      saved.setId(6L);
      return saved;
    });
    int thisYear = Year.now().getValue();

    MovieResponse result = movieService.create(request(thisYear));

    assertThat(result.releaseYear()).isEqualTo(thisYear);
  }

  @Test
  void createRejectsFutureYear() {
    int nextYear = Year.now().getValue() + 1;

    assertThatThrownBy(() -> movieService.create(request(nextYear)))
        .isInstanceOfSatisfying(ResponseStatusException.class,
            e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
    verify(movieRepository, never()).save(any());
  }

  @Test
  void updateOverwritesExistingMovie() {
    Movie existing = movie(1L, 5.0);
    existing.setTitle("Old title");
    when(movieRepository.findById(1L)).thenReturn(Optional.of(existing));

    MovieResponse result = movieService.update(1L, request(2010));

    assertThat(result.title()).isEqualTo("Inception");
    assertThat(result.rating()).isEqualTo(8.8);
    assertThat(existing.getTitle()).isEqualTo("Inception");
  }

  @Test
  void updateThrowsWhenMovieIsMissing() {
    when(movieRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> movieService.update(99L, request(2010)))
        .isInstanceOf(ResourceNotFoundException.class);
  }

  @Test
  void deleteRemovesReviewsThenMovie() {
    Movie existing = movie(1L, 8.8);
    when(movieRepository.findById(1L)).thenReturn(Optional.of(existing));

    movieService.delete(1L);

    verify(reviewRepository).deleteByMovieId(1L);
    verify(movieRepository).delete(existing);
  }

  @Test
  void deleteThrowsWhenMovieIsMissing() {
    when(movieRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> movieService.delete(99L))
        .isInstanceOf(ResourceNotFoundException.class);
    verify(reviewRepository, never()).deleteByMovieId(any());
    verify(movieRepository, never()).delete(any());
  }

  private static Movie movie(Long id, double rating) {
    Movie movie = new Movie();
    movie.setId(id);
    movie.setTitle("Inception");
    movie.setReleaseYear(2010);
    movie.setRating(rating);
    movie.setActors(List.of("Leonardo DiCaprio"));
    return movie;
  }

  private static MovieRequest request(int releaseYear) {
    return new MovieRequest("Inception", releaseYear, 8.8, List.of("Leonardo DiCaprio"));
  }
}

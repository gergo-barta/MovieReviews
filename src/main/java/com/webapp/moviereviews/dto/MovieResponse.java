package com.webapp.moviereviews.dto;

import com.webapp.moviereviews.entity.Movie;
import java.util.List;

public record MovieResponse(Long id, String title, Integer releaseYear, Double rating, List<String> actors){

    public static MovieResponse from(Movie movie){
        return new MovieResponse(movie.getId(), movie.getTitle(), movie.getReleaseYear(),
                movie.getRating(), List.copyOf(movie.getActors()));
    }
}

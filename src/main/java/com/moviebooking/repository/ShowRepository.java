package com.moviebooking.repository;

import com.moviebooking.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ShowRepository extends JpaRepository<Show, Long> {
    List<Show> findByMovieId(Long movieId);
    List<Show> findByTheatreId(Long theatreId);

    @Query("SELECT s FROM Show s WHERE s.movie.id = :movieId AND s.showTime >= :from AND s.status = 'SCHEDULED'")
    List<Show> findUpcomingShowsByMovie(@Param("movieId") Long movieId, @Param("from") LocalDateTime from);

    @Query("SELECT s FROM Show s WHERE s.theatre.id = :theatreId AND s.showTime >= :from AND s.status = 'SCHEDULED'")
    List<Show> findUpcomingShowsByTheatre(@Param("theatreId") Long theatreId, @Param("from") LocalDateTime from);
}

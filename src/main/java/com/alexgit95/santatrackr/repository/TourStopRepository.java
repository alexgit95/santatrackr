package com.alexgit95.santatrackr.repository;

import com.alexgit95.santatrackr.model.TourStop;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TourStopRepository extends JpaRepository<TourStop, Long> {

    List<TourStop> findAllByOrderByArrivalTimeAsc();
}

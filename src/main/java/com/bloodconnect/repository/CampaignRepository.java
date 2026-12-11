package com.bloodconnect.repository;

import com.bloodconnect.model.BloodCenter;
import com.bloodconnect.model.Campaign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface CampaignRepository extends JpaRepository<Campaign, Long> {

    List<Campaign> findByCenterOrderByDateAscStartTimeAsc(BloodCenter center);

    List<Campaign> findAllByOrderByDateDesc();

    @Query("select c from Campaign c where c.active = true and c.center.approved = true "
            + "and c.date >= :today order by c.date, c.startTime")
    List<Campaign> findUpcoming(@Param("today") LocalDate today);

    @Query("select c from Campaign c where c.active = true and c.center.approved = true "
            + "and c.date >= :today and lower(c.city) like :pattern order by c.date, c.startTime")
    List<Campaign> findUpcomingByCity(@Param("today") LocalDate today, @Param("pattern") String pattern);
}

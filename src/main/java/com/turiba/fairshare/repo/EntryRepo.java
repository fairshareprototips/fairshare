package com.turiba.fairshare.repo;

import com.turiba.fairshare.entity.Entry;
import com.turiba.fairshare.entity.Household;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface EntryRepo extends JpaRepository<Entry, Long> {

    @Query("""
            select e from Entry e
            where e.household = :h
              and e.entryDate >= :from
              and e.entryDate <= :to
            order by e.entryDate desc, e.id desc
            """)
    List<Entry> betweenDates(@Param("h") Household h,
                             @Param("from") LocalDate from,
                             @Param("to") LocalDate to);
}

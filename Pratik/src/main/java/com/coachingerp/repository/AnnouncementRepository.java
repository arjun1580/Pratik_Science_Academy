package com.coachingerp.repository;

import com.coachingerp.entity.AudienceType;
import com.coachingerp.entity.Announcement;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    Page<Announcement> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("""
            select a
            from Announcement a
            where a.audienceType in :audienceTypes
               or (a.audienceType = :studentType and a.audienceId = :studentId)
               or (a.audienceType = :batchType and a.audienceId = :batchId)
            order by a.createdAt desc
            """)
    Page<Announcement> findVisibleToStudent(@Param("audienceTypes") Collection<AudienceType> audienceTypes,
                                             @Param("studentType") AudienceType studentType,
                                             @Param("studentId") Long studentId,
                                             @Param("batchType") AudienceType batchType,
                                             @Param("batchId") Long batchId,
                                             Pageable pageable);
}

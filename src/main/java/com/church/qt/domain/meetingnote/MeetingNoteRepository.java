package com.church.qt.domain.meetingnote;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MeetingNoteRepository extends JpaRepository<MeetingNote, Long> {
    @Query("""
            select meetingNote
            from MeetingNote meetingNote
            join fetch meetingNote.createdByTeacher
            order by meetingNote.updatedAt desc, meetingNote.id desc
        """)
    List<MeetingNote> findAllWithAuthorOrderByUpdatedAtDesc();

    @Query("""
            select meetingNote
            from MeetingNote meetingNote
            join fetch meetingNote.createdByTeacher
            where meetingNote.id = :meetingNoteId
        """)
    Optional<MeetingNote> findDetailById(@Param("meetingNoteId") Long meetingNoteId);
}

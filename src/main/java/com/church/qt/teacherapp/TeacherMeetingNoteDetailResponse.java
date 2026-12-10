package com.church.qt.teacherapp;

import com.church.qt.domain.meetingnote.MeetingNote;

public record TeacherMeetingNoteDetailResponse(
        Long noteId,
        String title,
        String content,
        String authorName,
        String createdAt,
        String updatedAt,
        boolean canEdit,
        boolean canDelete
) {
    public static TeacherMeetingNoteDetailResponse from(MeetingNote meetingNote, boolean canManage) {
        return new TeacherMeetingNoteDetailResponse(
                meetingNote.getId(),
                meetingNote.getTitle(),
                meetingNote.getContent(),
                meetingNote.getCreatedByTeacher().getTeacherName(),
                meetingNote.getCreatedAt() == null ? null : meetingNote.getCreatedAt().toString(),
                meetingNote.getUpdatedAt() == null ? null : meetingNote.getUpdatedAt().toString(),
                canManage,
                canManage
        );
    }
}

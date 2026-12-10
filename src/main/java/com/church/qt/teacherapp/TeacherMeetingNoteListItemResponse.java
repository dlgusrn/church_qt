package com.church.qt.teacherapp;

import com.church.qt.domain.meetingnote.MeetingNote;

public record TeacherMeetingNoteListItemResponse(
        Long noteId,
        String title,
        String preview,
        String authorName,
        String createdAt,
        String updatedAt
) {
    public static TeacherMeetingNoteListItemResponse from(MeetingNote meetingNote) {
        return new TeacherMeetingNoteListItemResponse(
                meetingNote.getId(),
                meetingNote.getTitle(),
                buildPreview(meetingNote.getContent()),
                meetingNote.getCreatedByTeacher().getTeacherName(),
                meetingNote.getCreatedAt() == null ? null : meetingNote.getCreatedAt().toString(),
                meetingNote.getUpdatedAt() == null ? null : meetingNote.getUpdatedAt().toString()
        );
    }

    private static String buildPreview(String content) {
        String normalized = String.valueOf(content == null ? "" : content)
                .replaceAll("`{1,3}", " ")
                .replaceAll("[#>*_\\-\\[\\]()]", " ")
                .replaceAll("\\s+", " ")
                .trim();
        if (normalized.length() <= 120) {
            return normalized;
        }
        return normalized.substring(0, 120) + "...";
    }
}

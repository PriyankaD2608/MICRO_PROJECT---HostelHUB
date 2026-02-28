package com.priyanka.hostelmanagement.models;

import com.google.firebase.Timestamp;

public class Notice {
    private String noticeId;
    private String title;
    private String content;
    private String postedBy;
    private Timestamp timestamp;

    public Notice() {}

    public Notice(String noticeId, String title, String content, String postedBy) {
        this.noticeId = noticeId;
        this.title = title;
        this.content = content;
        this.postedBy = postedBy;
        this.timestamp = Timestamp.now();
    }

    public String getNoticeId() { return noticeId; }
    public void setNoticeId(String noticeId) { this.noticeId = noticeId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getPostedBy() { return postedBy; }
    public void setPostedBy(String postedBy) { this.postedBy = postedBy; }

    public Timestamp getTimestamp() { return timestamp; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }
}

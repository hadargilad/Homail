package com.example.myapplication.models;


import com.google.gson.annotations.SerializedName;

import java.util.Date;
import java.util.List;
import java.util.Map;
import com.google.gson.annotations.SerializedName;

public class Email {

    @SerializedName("_id")
    private String id;
    private String sender;
    private String senderName;
    private String senderEmail;
    private List<String> recipients;
    private String subject;
    private String body;
    private Date createdAt;
    private Map<String, List<String>> labels;

    private boolean saveAsDraft;

    public Email() {

    }


    public boolean isSaveAsDraft() {
        return saveAsDraft;
    }

    public void setSaveAsDraft(boolean saveAsDraft) {
        this.saveAsDraft = saveAsDraft;
    }

    public Date getDate() { return this.createdAt; }

    public String getId() { return id; }

    public Map<String, List<String>> getLabels() {
        return labels;
    }

    public void setId(String id) { this.id = id; }

    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getSenderEmail() { return senderEmail; }
    public void setSenderEmail(String senderEmail) { this.senderEmail = senderEmail; }

    public List<String> getRecipients() { return recipients; }
    public void setRecipients(List<String> recipients) { this.recipients = recipients; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public void setLabels(Map<String, List<String>> labels) { this.labels = labels; }
}

package com.example.myapplication.models;

public class CreateEmailRequest {
    private String recipient;
    private String subject;
    private String body;
    private boolean saveAsDraft;

    public CreateEmailRequest(String recipient, String subject, String body, boolean saveAsDraft) {
        this.recipient = recipient;
        this.subject = subject;
        this.body = body;
        this.saveAsDraft = saveAsDraft;
    }

    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public boolean isSaveAsDraft() { return saveAsDraft; }
    public void setSaveAsDraft(boolean saveAsDraft) { this.saveAsDraft = saveAsDraft; }
}

package com.example.myapplication.models;

public class LabelRequest {
    private int labelId;

    public LabelRequest(int labelId) {
        this.labelId = labelId;
    }

    public int getLabelId() {
        return labelId;
    }

    public void setLabelId(int labelId) {
        this.labelId = labelId;
    }
}

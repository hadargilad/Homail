package com.example.myapplication.models;

/**
 * Request body for creating (or updating) a label via the API.
 */
public class LabelRequest {

    private String labelId;
    private String name;

    /** No‑arg constructor for deserialization */
    public LabelRequest() { }

    /**
     * Construct a new LabelRequest.
     *
     * @param name the label’s name
     */
    public LabelRequest(String name) {
        this.name = name;
    }

    /**
     * @return the label’s ID
     */
    public String getLabelId() {
        return labelId;
    }

    /**
     * @param labelId the label’s ID to set
     */
    public void setLabelId(String labelId) {
        this.labelId = labelId;
    }

    /**
     * @return the label’s name
     */

    public String getName() {
        return name;
    }

    /**
     * @param name the label’s name to set
     */
    public void setName(String name) {
        this.name = name;
    }
}

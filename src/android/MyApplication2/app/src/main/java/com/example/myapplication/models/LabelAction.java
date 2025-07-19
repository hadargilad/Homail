// File: app/src/main/java/com/example/myapplication/models/LabelAction.java
package com.example.myapplication.models;
import com.example.myapplication.models.Label;

/**
 * Represents a user action (edit or delete) on a Label in the UI.
 */
public class LabelAction {
    public enum Type {
        EDIT,
        DELETE
    }

    private final Label label;
    private final Type action;

    /**
     * @param label  the Label being acted upon
     * @param action the type of action (EDIT or DELETE)
     */
    public LabelAction(Label label, Type action) {
        this.label = label;
        this.action = action;
    }

    /** @return the Label this action applies to */
    public Label getLabel() {
        return label;
    }

    /** @return the action type (EDIT or DELETE) */
    public Type getAction() {
        return action;
    }
}

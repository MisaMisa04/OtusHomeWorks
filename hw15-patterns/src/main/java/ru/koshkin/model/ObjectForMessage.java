package ru.koshkin.model;

import java.util.List;

public class ObjectForMessage implements Cloneable {
    private List<String> data;

    public List<String> getData() {
        return data;
    }

    public void setData(List<String> data) {
        this.data = data;
    }

    @Override
    public ObjectForMessage clone() {
        try {
            ObjectForMessage copy=(ObjectForMessage) super.clone();
            copy.data=List.copyOf(this.data);
            return copy;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}

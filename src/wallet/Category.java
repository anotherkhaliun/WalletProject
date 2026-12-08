package wallet;

import java.io.Serializable;

public class Category implements Serializable {
    private String name;
    private RecordType type;

    public Category(String name, RecordType type) {
        this.name = name;
        this.type = type;
    }
    public String getName() {
        return name;
    }
    public RecordType getType() {
        return type;
    }

    @Override public String toString() {
        return name;
    }

}

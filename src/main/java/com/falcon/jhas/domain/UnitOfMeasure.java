package com.falcon.jhas.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Objects;

@Document("unit_of_measure")
public class UnitOfMeasure {

    @Id
    private String name;

    private String shortcut;

    private String description;

    public UnitOfMeasure() {
    }

    private UnitOfMeasure(String name, String shortcut) {
        this.name = name;
        this.shortcut = shortcut;
    }

    public static UnitOfMeasure createBaseObject(String name, String shortcut) {
        return new UnitOfMeasure(name, shortcut);
    }

    public String getName() {
        return name;
    }

    public String getShortcut() {
        return shortcut;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UnitOfMeasure that = (UnitOfMeasure) o;
        return Objects.equals(name, that.name) && Objects.equals(shortcut, that.shortcut) && Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, shortcut, description);
    }

    @Override
    public String toString() {
        return "UnitOfMeasure{" +
                "name='" + name + '\'' +
                ", shortcut='" + shortcut + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}

package com.epam.rd.autocode.spring.project.model.enums;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum AgeGroup {
    CHILD(1),
    TEEN(2),
    ADULT(3),
    OTHER(4);

    private final Integer id;

    AgeGroup(Integer id) {
        this.id = id;
    }

    public static AgeGroup fromId(Integer id) {
        if (id == null) {return null;}
        for (AgeGroup ageGroup : values()) {
            if (ageGroup.id.equals(id))
                return ageGroup;
            }
        throw new IllegalArgumentException("Age group with id " + id + " does not exist");
    }

    public static Integer fromName(String name) {
        if (name == null) {return null;}
        return Arrays.stream(AgeGroup.values())
                .filter(value -> value.name().equals(name))
                .map(AgeGroup::getId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Age group with name " + name + " does not exist"));
    }

    @Override
    public String toString() {
        return String.valueOf(id);
    }
}
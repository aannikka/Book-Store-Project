package com.epam.rd.autocode.spring.project.model.enums;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum Language {
    ENGLISH(1),
    SPANISH(2),
    FRENCH(3),
    GERMAN(4),
    JAPANESE(5),
    UKRAINIAN(6),
    OTHER(7);

    private final Integer id;

    Language(Integer id) {
        this.id = id;
    }

    public static Language fromId(Integer id) {
        if (id == null) {return null;}
        for (Language language : values()) {
            if (language.id.equals(id))
                return language;
        }
        throw new IllegalArgumentException("Language with id " + id + " does not exist");
    }

    public static Integer fromName(String name) {
        if (name == null) {return null;}
        return Arrays.stream(Language.values())
                .filter(value -> value.name().equals(name))
                .map(Language::getId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Age group with name " + name + " does not exist"));
    }


    @Override
    public String toString() {
        return String.valueOf(id);
    }
}



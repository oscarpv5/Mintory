package com.oscar.mintory.model.api;

import java.util.List;

public class GameDetailResponse {
    public String description_raw;
    public List<Developer> developers;

    public static class Developer {
        public String name;
    }
}
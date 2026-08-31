package com.eshoppingzone.web.dto;

import lombok.Data;

@Data
public class CreateCategoryRequest {
    private String name;
    private String description;
    private String iconUrl;
}

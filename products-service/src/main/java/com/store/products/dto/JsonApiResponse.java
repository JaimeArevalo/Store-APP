package com.store.products.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class JsonApiResponse {

    private Object data;
    private PageResponseDTO.PageMeta meta;
    private PageResponseDTO.PageLinks links;

    public static JsonApiResponse single(Object attributes) {
        return JsonApiResponse.builder()
                .data(Map.of(
                        "type", "products",
                        "attributes", attributes
                ))
                .build();
    }

    public static JsonApiResponse singleWithId(String id, Object attributes) {
        return JsonApiResponse.builder()
                .data(Map.of(
                        "id", id,
                        "type", "products",
                        "attributes", attributes
                ))
                .build();
    }

    public static JsonApiResponse list(List<?> data, PageResponseDTO.PageMeta meta, PageResponseDTO.PageLinks links) {
        return JsonApiResponse.builder()
                .data(data)
                .meta(meta)
                .links(links)
                .build();
    }
}

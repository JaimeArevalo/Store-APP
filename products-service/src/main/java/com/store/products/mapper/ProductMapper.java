package com.store.products.mapper;

import com.store.products.domain.Product;
import com.store.products.dto.ProductRequestDTO;
import com.store.products.dto.ProductResponseDTO;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ProductMapper {

    ProductResponseDTO toResponseDTO(Product product);

    List<ProductResponseDTO> toResponseDTOList(List<Product> products);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "status", expression = "java(mapStatus(dto.getStatus()))")
    Product toEntity(ProductRequestDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "status", expression = "java(mapStatus(dto.getStatus()))")
    void updateEntity(@MappingTarget Product product, ProductRequestDTO dto);

    default Product.ProductStatus mapStatus(ProductRequestDTO.ProductStatus status) {
        if (status == null) {
            return Product.ProductStatus.ACTIVE;
        }
        return Product.ProductStatus.valueOf(status.name());
    }
}

package com.hackerrank.sample.item.mapper;

import com.hackerrank.sample.item.dto.ItemResponse;
import com.hackerrank.sample.item.dto.ItemVariationResponse;
import com.hackerrank.sample.item.model.Item;
import com.hackerrank.sample.item.model.ItemVariation;
import java.util.List;

public interface ItemMapper {

    ItemResponse toResponse(Item item);

    ItemResponse toResponse(Item item, String selectedVariationCode);

    List<ItemResponse> toResponseList(List<Item> items);

    ItemVariationResponse toVariationResponse(ItemVariation variation);
}
package com.hackerrank.sample.item.service;

import com.hackerrank.sample.item.dto.ItemResponse;
import java.util.List;

public interface ItemService {

    ItemResponse getItemDetailById(String id);

    List<ItemResponse> getAllItems();
}

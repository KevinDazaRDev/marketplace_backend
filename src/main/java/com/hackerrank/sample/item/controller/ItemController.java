package com.hackerrank.sample.item.controller;

import com.hackerrank.sample.item.dto.ItemResponse;
import com.hackerrank.sample.item.service.ItemService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public List<ItemResponse> getAllItems() {
        return itemService.getAllItems();
    }

    @GetMapping("/{id}")
    public ItemResponse getItemDetailById(
            @PathVariable String id,
            @RequestParam(name = "variationCode", required = false) String variationCode
    ) {
        return itemService.getItemDetailById(id, variationCode);
    }

    @GetMapping("/variations/{variationCode}")
    public ItemResponse getItemDetailByVariationCode(@PathVariable String variationCode) {
        return itemService.getItemDetailByVariationCode(variationCode);
    }
}
package com.hackerrank.sample.item.service;

import com.hackerrank.sample.exception.BadResourceRequestException;
import com.hackerrank.sample.exception.NoSuchResourceFoundException;
import com.hackerrank.sample.item.dto.ItemResponse;
import com.hackerrank.sample.item.mapper.ItemMapper;
import com.hackerrank.sample.item.model.Item;
import com.hackerrank.sample.item.model.ItemVariation;
import com.hackerrank.sample.item.model.ItemVariationAttribute;
import com.hackerrank.sample.item.repository.ItemRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("itemService")
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;

    public ItemServiceImpl(ItemRepository itemRepository, ItemMapper itemMapper) {
        this.itemRepository = itemRepository;
        this.itemMapper = itemMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public ItemResponse getItemDetailById(String id) {
        Item item = itemRepository.findItemDetailById(id)
                .orElseThrow(() -> new NoSuchResourceFoundException("No item with given id found."));

        validateVariationAttributeSchema(item);
        String defaultVariationCode = resolveDefaultVariationCode(item);
        if (defaultVariationCode == null) {
            return itemMapper.toResponse(item);
        }
        return itemMapper.toResponse(item, defaultVariationCode);
    }

    @Override
    @Transactional(readOnly = true)
    public ItemResponse getItemDetailById(String id, String variationCode) {
        if (variationCode == null || variationCode.isBlank()) {
            return getItemDetailById(id);
        }

        Item item = itemRepository.findItemDetailById(id)
                .orElseThrow(() -> new NoSuchResourceFoundException("No item with given id found."));

        validateVariationAttributeSchema(item);
        if (!containsVariationCode(item, variationCode)) {
            throw new BadResourceRequestException("Variation code " + variationCode + " does not belong to item " + id + ".");
        }
        return itemMapper.toResponse(item, variationCode);
    }

    @Override
    @Transactional(readOnly = true)
    public ItemResponse getItemDetailByVariationCode(String variationCode) {
        Item item = itemRepository.findItemDetailByVariationCode(variationCode)
                .orElseThrow(() -> new NoSuchResourceFoundException("No item with given variation code found."));

        validateVariationAttributeSchema(item);
        return itemMapper.toResponse(item, variationCode);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ItemResponse> getAllItems() {
        List<Item> items = itemRepository.findAllDetail();
        for (Item item : items) {
            validateVariationAttributeSchema(item);
        }
        return itemMapper.toResponseList(items);
    }

    private void validateVariationAttributeSchema(Item item) {
        if (item == null || item.getVariations() == null || item.getVariations().isEmpty()) {
            return;
        }

        Set<String> expectedSchema = null;
        for (ItemVariation variation : item.getVariations()) {
            if (variation == null) {
                continue;
            }

            Set<String> currentSchema = new LinkedHashSet<>();
            if (variation.getAttributes() != null) {
                for (ItemVariationAttribute attribute : variation.getAttributes()) {
                    if (attribute == null || attribute.getName() == null || attribute.getName().isBlank()) {
                        continue;
                    }
                    currentSchema.add(attribute.getName());
                }
            }

            if (expectedSchema == null) {
                expectedSchema = currentSchema;
                continue;
            }

            if (!expectedSchema.equals(currentSchema)) {
                throw new BadResourceRequestException("Invalid item data: all variations for item "
                        + item.getId()
                        + " must expose the same attribute fields.");
            }
        }
    }

    private boolean containsVariationCode(Item item, String variationCode) {
        if (item == null || item.getVariations() == null || item.getVariations().isEmpty()) {
            return false;
        }

        for (ItemVariation variation : item.getVariations()) {
            if (variation == null || variation.getVariationCode() == null || variation.getVariationCode().isBlank()) {
                continue;
            }
            if (variation.getVariationCode().equals(variationCode)) {
                return true;
            }
        }
        return false;
    }

    private String resolveDefaultVariationCode(Item item) {
        if (item == null || item.getVariations() == null || item.getVariations().isEmpty()) {
            return null;
        }

        String firstValidVariationCode = null;
        for (ItemVariation variation : item.getVariations()) {
            if (variation == null || variation.getVariationCode() == null || variation.getVariationCode().isBlank()) {
                continue;
            }

            if (firstValidVariationCode == null) {
                firstValidVariationCode = variation.getVariationCode();
            }

            if (variation.getAvailableQuantity() > 0) {
                return variation.getVariationCode();
            }
        }
        return firstValidVariationCode;
    }
}

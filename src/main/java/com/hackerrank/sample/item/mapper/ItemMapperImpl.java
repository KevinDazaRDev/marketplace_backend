package com.hackerrank.sample.item.mapper;

import com.hackerrank.sample.item.dto.ItemAttributeResponse;
import com.hackerrank.sample.item.dto.ItemPictureResponse;
import com.hackerrank.sample.item.dto.ItemResponse;
import com.hackerrank.sample.item.dto.ItemVariationAttributeResponse;
import com.hackerrank.sample.item.dto.ItemVariationResponse;
import com.hackerrank.sample.item.dto.VariationDefinitionResponse;
import com.hackerrank.sample.item.model.Item;
import com.hackerrank.sample.item.model.ItemAttribute;
import com.hackerrank.sample.item.model.ItemPicture;
import com.hackerrank.sample.item.model.ItemVariation;
import com.hackerrank.sample.item.model.ItemVariationAttribute;
import com.hackerrank.sample.item.model.ItemVariationPicture;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class ItemMapperImpl implements ItemMapper {

    private static final int MAX_PICTURES_PER_PRODUCT = 10;

    @Override
    public ItemResponse toResponse(Item item) {
        return toResponse(item, null);
    }

    @Override
    public ItemResponse toResponse(Item item, String selectedVariationCode) {
        if (item == null) {
            return null;
        }

        ItemResponse response = new ItemResponse();
        response.setId(item.getId());
        response.setSiteId(item.getSiteId());
        response.setStatus(item.getStatus());
        response.setDomainId(item.getDomainId());
        response.setCategoryId(item.getCategoryId());
        response.setProductIdentifier(item.getProductIdentifier());
        response.setTitle(item.getTitle());
        response.setCondition(item.getCondition());
        response.setSoldQuantity(item.getSoldQuantity());
        response.setAvailableQuantity(item.getAvailableQuantity());
        response.setPriceAmount(item.getPriceAmount());
        response.setCurrencyId(item.getCurrencyId());
        response.setOriginalPriceAmount(item.getOriginalPriceAmount());
        response.setDiscountPercent(item.getDiscountPercent());
        response.setSellerId(item.getSellerId());
        response.setSellerNickname(item.getSellerNickname());
        response.setSellerReputation(item.getSellerReputation());
        response.setDescriptionPlainText(item.getDescriptionPlainText());

        response.setPictures(toPictureResponseList(item.getPictures()));
        response.setAttributes(toAttributeResponseList(item.getAttributes()));
        response.setVariations(toVariationResponseList(item.getVariations(), item.getPriceAmount(), item.getCurrencyId()));
        response.setVariationDefinitions(toVariationDefinitionResponseList(item.getVariations()));

        applySelectedVariationOverrides(response, item, selectedVariationCode);
        return response;
    }

    @Override
    public List<ItemResponse> toResponseList(List<Item> items) {
        if (items == null) {
            return new ArrayList<>();
        }

        List<ItemResponse> responses = new ArrayList<>();
        for (Item item : items) {
            responses.add(toResponse(item));
        }
        return responses;
    }

    @Override
    public ItemVariationResponse toVariationResponse(ItemVariation variation) {
        return toVariationResponse(variation, null, null);
    }

    private void applySelectedVariationOverrides(ItemResponse response, Item item, String selectedVariationCode) {
        if (selectedVariationCode == null || selectedVariationCode.isBlank()) {
            return;
        }

        Optional<ItemVariation> selectedVariationOpt = findVariationByCode(item.getVariations(), selectedVariationCode);
        if (selectedVariationOpt.isEmpty()) {
            return;
        }

        ItemVariation selectedVariation = selectedVariationOpt.get();
        response.setSelectedVariation(selectedVariationCode);
        response.setVariationResolved(true);

        if (selectedVariation.getTitleOverride() != null && !selectedVariation.getTitleOverride().isBlank()) {
            response.setTitle(selectedVariation.getTitleOverride());
        }

        if (selectedVariation.getProductIdentifierOverride() != null
                && !selectedVariation.getProductIdentifierOverride().isBlank()) {
            response.setProductIdentifier(selectedVariation.getProductIdentifierOverride());
        }

        if (selectedVariation.getDescriptionPlainTextOverride() != null
                && !selectedVariation.getDescriptionPlainTextOverride().isBlank()) {
            response.setDescriptionPlainText(selectedVariation.getDescriptionPlainTextOverride());
        }

        response.setAvailableQuantity(selectedVariation.getAvailableQuantity());
        response.setPriceAmount(resolveVariationPrice(selectedVariation.getPriceAmount(), item.getPriceAmount()));
        response.setOriginalPriceAmount(resolveVariationPrice(selectedVariation.getOriginalPriceAmount(), item.getOriginalPriceAmount()));
        response.setDiscountPercent(resolveVariationPrice(selectedVariation.getDiscountPercent(), item.getDiscountPercent()));
        response.setCurrencyId(resolveVariationCurrency(selectedVariation.getCurrencyId(), item.getCurrencyId()));

        List<ItemAttributeResponse> mergedAttributes = mergeBaseAndSelectedAttributes(
                response.getAttributes(),
                selectedVariation.getAttributes()
        );
        response.setAttributes(mergedAttributes);

        List<ItemPictureResponse> selectedPictures = toSelectedPictureResponseList(item.getPictures(), selectedVariation.getPictures());
        if (!selectedPictures.isEmpty()) {
            response.setPictures(selectedPictures);
        }
    }

    private Optional<ItemVariation> findVariationByCode(List<ItemVariation> variations, String selectedVariationCode) {
        if (variations == null) {
            return Optional.empty();
        }

        for (ItemVariation variation : variations) {
            if (variation == null || variation.getVariationCode() == null) {
                continue;
            }
            if (variation.getVariationCode().equals(selectedVariationCode)) {
                return Optional.of(variation);
            }
        }
        return Optional.empty();
    }

    private ItemVariationResponse toVariationResponse(ItemVariation variation, BigDecimal basePriceAmount, String baseCurrencyId) {
        if (variation == null) {
            return null;
        }

        ItemVariationResponse response = new ItemVariationResponse();
        response.setVariationCode(variation.getVariationCode());
        response.setAvailableQuantity(variation.getAvailableQuantity());
        response.setPriceAmount(resolveVariationPrice(variation.getPriceAmount(), basePriceAmount));
        response.setCurrencyId(resolveVariationCurrency(variation.getCurrencyId(), baseCurrencyId));
        response.setAttributes(toVariationAttributeResponseList(variation.getAttributes()));
        response.setPictureIds(toVariationPictureIdList(variation.getPictures()));
        return response;
    }

    private List<ItemPictureResponse> toPictureResponseList(List<ItemPicture> pictures) {
        if (pictures == null) {
            return new ArrayList<>();
        }

        Map<String, ItemPictureResponse> uniquePictures = new LinkedHashMap<>();
        for (ItemPicture picture : pictures) {
            if (picture == null || picture.getPictureCode() == null || picture.getPictureCode().isBlank()) {
                continue;
            }

            if (uniquePictures.containsKey(picture.getPictureCode())) {
                continue;
            }

            ItemPictureResponse response = new ItemPictureResponse();
            response.setPictureCode(picture.getPictureCode());
            response.setUrl(picture.getUrl());
            response.setPosition(picture.getPosition());
            uniquePictures.put(picture.getPictureCode(), response);

            if (uniquePictures.size() == MAX_PICTURES_PER_PRODUCT) {
                break;
            }
        }
        return new ArrayList<>(uniquePictures.values());
    }

    private List<ItemPictureResponse> toSelectedPictureResponseList(List<ItemPicture> itemPictures, List<ItemVariationPicture> selectedPictures) {
        if (itemPictures == null || selectedPictures == null) {
            return new ArrayList<>();
        }

        Map<String, ItemPicture> picturesByCode = new LinkedHashMap<>();
        for (ItemPicture picture : itemPictures) {
            if (picture == null || picture.getPictureCode() == null || picture.getPictureCode().isBlank()) {
                continue;
            }
            picturesByCode.putIfAbsent(picture.getPictureCode(), picture);
        }

        List<ItemPictureResponse> resolved = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        for (ItemVariationPicture variationPicture : selectedPictures) {
            if (variationPicture == null || variationPicture.getPicture() == null) {
                continue;
            }
            String pictureCode = variationPicture.getPicture().getPictureCode();
            if (pictureCode == null || pictureCode.isBlank() || seen.contains(pictureCode)) {
                continue;
            }

            ItemPicture picture = picturesByCode.getOrDefault(pictureCode, variationPicture.getPicture());
            ItemPictureResponse response = new ItemPictureResponse();
            response.setPictureCode(pictureCode);
            response.setUrl(picture.getUrl());
            response.setPosition(picture.getPosition());
            resolved.add(response);
            seen.add(pictureCode);

            if (resolved.size() == MAX_PICTURES_PER_PRODUCT) {
                break;
            }
        }
        return resolved;
    }

    private List<ItemAttributeResponse> toAttributeResponseList(List<ItemAttribute> attributes) {
        if (attributes == null) {
            return new ArrayList<>();
        }

        List<ItemAttributeResponse> responses = new ArrayList<>();
        for (ItemAttribute attribute : attributes) {
            if (attribute == null) {
                continue;
            }
            ItemAttributeResponse response = new ItemAttributeResponse();
            response.setTechnicalName(attribute.getName());
            response.setName(toDisplayName(attribute.getName()));
            response.setValueName(attribute.getValueName());
            responses.add(response);
        }
        return responses;
    }

    private List<ItemVariationResponse> toVariationResponseList(List<ItemVariation> variations, BigDecimal basePriceAmount, String baseCurrencyId) {
        if (variations == null) {
            return new ArrayList<>();
        }

        List<String> variationAttributeSchema = collectVariationAttributeSchema(variations);
        List<ItemVariationResponse> responses = new ArrayList<>();
        for (ItemVariation variation : variations) {
            if (variation == null) {
                continue;
            }
            ItemVariationResponse mappedVariation = toVariationResponse(variation, basePriceAmount, baseCurrencyId);
            mappedVariation.setAttributes(
                    normalizeVariationAttributes(mappedVariation.getAttributes(), variationAttributeSchema)
            );
            responses.add(mappedVariation);
        }
        return responses;
    }

    private List<String> collectVariationAttributeSchema(List<ItemVariation> variations) {
        Set<String> schema = new LinkedHashSet<>();
        for (ItemVariation variation : variations) {
            if (variation == null || variation.getAttributes() == null) {
                continue;
            }
            for (ItemVariationAttribute attribute : variation.getAttributes()) {
                if (attribute == null || attribute.getName() == null || attribute.getName().isBlank()) {
                    continue;
                }
                schema.add(attribute.getName());
            }
        }
        return new ArrayList<>(schema);
    }

    private List<ItemVariationAttributeResponse> normalizeVariationAttributes(
            List<ItemVariationAttributeResponse> attributes,
            List<String> schema
    ) {
        if (schema == null || schema.isEmpty()) {
            return attributes == null ? new ArrayList<>() : attributes;
        }

        Map<String, ItemVariationAttributeResponse> attributesByTechnicalName = new LinkedHashMap<>();
        if (attributes != null) {
            for (ItemVariationAttributeResponse attribute : attributes) {
                if (attribute == null || attribute.getTechnicalName() == null || attribute.getTechnicalName().isBlank()) {
                    continue;
                }
                attributesByTechnicalName.putIfAbsent(attribute.getTechnicalName(), attribute);
            }
        }

        List<ItemVariationAttributeResponse> normalized = new ArrayList<>();
        for (String technicalName : schema) {
            ItemVariationAttributeResponse existing = attributesByTechnicalName.get(technicalName);
            if (existing != null) {
                normalized.add(existing);
                continue;
            }

            ItemVariationAttributeResponse placeholder = new ItemVariationAttributeResponse();
            placeholder.setTechnicalName(technicalName);
            placeholder.setName(toDisplayName(technicalName));
            placeholder.setValueName(null);
            normalized.add(placeholder);
        }

        return normalized;
    }
    private List<ItemAttributeResponse> mergeBaseAndSelectedAttributes(
            List<ItemAttributeResponse> baseAttributes,
            List<ItemVariationAttribute> selectedAttributes
    ) {
        List<ItemAttributeResponse> base = baseAttributes == null ? new ArrayList<>() : new ArrayList<>(baseAttributes);
        if (selectedAttributes == null || selectedAttributes.isEmpty()) {
            return base;
        }

        Map<String, ItemAttributeResponse> byTechnicalName = new LinkedHashMap<>();
        for (ItemAttributeResponse baseAttribute : base) {
            if (baseAttribute == null || baseAttribute.getTechnicalName() == null) {
                continue;
            }
            byTechnicalName.put(baseAttribute.getTechnicalName(), baseAttribute);
        }

        for (ItemVariationAttribute selectedAttribute : selectedAttributes) {
            if (selectedAttribute == null || selectedAttribute.getName() == null) {
                continue;
            }

            String targetTechnicalName = resolveTargetTechnicalName(selectedAttribute.getName(), byTechnicalName);
            ItemAttributeResponse existing = byTechnicalName.get(targetTechnicalName);

            if (existing != null) {
                existing.setValueName(selectedAttribute.getValueName());
                continue;
            }

            ItemAttributeResponse appended = new ItemAttributeResponse();
            appended.setTechnicalName(selectedAttribute.getName());
            appended.setName(toDisplayName(selectedAttribute.getName()));
            appended.setValueName(selectedAttribute.getValueName());
            base.add(appended);
            byTechnicalName.put(appended.getTechnicalName(), appended);
        }

        return base;
    }

    private String resolveTargetTechnicalName(String selectedTechnicalName, Map<String, ItemAttributeResponse> baseByTechnicalName) {
        if ("STORAGE".equals(selectedTechnicalName) && baseByTechnicalName.containsKey("INTERNAL_STORAGE")) {
            return "INTERNAL_STORAGE";
        }
        return selectedTechnicalName;
    }
    private List<ItemAttributeResponse> toSelectedAttributeResponseList(List<ItemVariationAttribute> attributes) {
        if (attributes == null) {
            return new ArrayList<>();
        }

        List<ItemAttributeResponse> responses = new ArrayList<>();
        for (ItemVariationAttribute attribute : attributes) {
            if (attribute == null) {
                continue;
            }
            ItemAttributeResponse response = new ItemAttributeResponse();
            response.setTechnicalName(attribute.getName());
            response.setName(toDisplayName(attribute.getName()));
            response.setValueName(attribute.getValueName());
            responses.add(response);
        }
        return responses;
    }

    private List<ItemVariationAttributeResponse> toVariationAttributeResponseList(List<ItemVariationAttribute> attributes) {
        if (attributes == null) {
            return new ArrayList<>();
        }

        List<ItemVariationAttributeResponse> responses = new ArrayList<>();
        for (ItemVariationAttribute attribute : attributes) {
            if (attribute == null) {
                continue;
            }
            ItemVariationAttributeResponse response = new ItemVariationAttributeResponse();
            response.setTechnicalName(attribute.getName());
            response.setName(toDisplayName(attribute.getName()));
            response.setValueName(attribute.getValueName());
            responses.add(response);
        }
        return responses;
    }

    private List<String> toVariationPictureIdList(List<ItemVariationPicture> pictures) {
        if (pictures == null) {
            return new ArrayList<>();
        }

        Set<String> uniquePictureIds = new LinkedHashSet<>();
        for (ItemVariationPicture picture : pictures) {
            if (picture == null || picture.getPicture() == null || picture.getPicture().getPictureCode() == null) {
                continue;
            }

            uniquePictureIds.add(picture.getPicture().getPictureCode());
            if (uniquePictureIds.size() == MAX_PICTURES_PER_PRODUCT) {
                break;
            }
        }
        return new ArrayList<>(uniquePictureIds);
    }

    private List<VariationDefinitionResponse> toVariationDefinitionResponseList(List<ItemVariation> variations) {
        if (variations == null) {
            return new ArrayList<>();
        }

        Map<String, Set<String>> definitionValues = new LinkedHashMap<>();

        for (ItemVariation variation : variations) {
            if (variation == null || variation.getAttributes() == null) {
                continue;
            }
            for (ItemVariationAttribute attribute : variation.getAttributes()) {
                if (attribute == null || attribute.getName() == null) {
                    continue;
                }
                if (attribute.getValueName() == null || attribute.getValueName().isBlank()) {
                    continue;
                }
                definitionValues
                        .computeIfAbsent(attribute.getName(), key -> new LinkedHashSet<>())
                        .add(attribute.getValueName());
            }
        }

        List<VariationDefinitionResponse> definitions = new ArrayList<>();
        for (Map.Entry<String, Set<String>> entry : definitionValues.entrySet()) {
            VariationDefinitionResponse definition = new VariationDefinitionResponse();
            definition.setTechnicalName(entry.getKey());
            definition.setName(toDisplayName(entry.getKey()));
            definition.setValueNames(new ArrayList<>(entry.getValue()));
            definitions.add(definition);
        }

        return definitions;
    }

    private BigDecimal resolveVariationPrice(BigDecimal variationValue, BigDecimal baseValue) {
        if (variationValue != null) {
            return variationValue;
        }
        return baseValue;
    }

    private String resolveVariationCurrency(String variationCurrencyId, String baseCurrencyId) {
        if (variationCurrencyId != null && !variationCurrencyId.isBlank()) {
            return variationCurrencyId;
        }
        return baseCurrencyId;
    }

    private String toDisplayName(String technicalName) {
        if (technicalName == null || technicalName.isBlank()) {
            return technicalName;
        }

        String normalized = technicalName.trim().toLowerCase(Locale.ROOT).replace('_', ' ');
        String[] parts = normalized.split("\\s+");
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i];
            if (part.isEmpty()) {
                continue;
            }
            result.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) {
                result.append(part.substring(1));
            }
            if (i < parts.length - 1) {
                result.append(' ');
            }
        }
        return result.toString();
    }
}

package com.hackerrank.sample.item.mapper;

import com.hackerrank.sample.item.dto.ItemAttributeResponse;
import com.hackerrank.sample.item.dto.ItemPictureResponse;
import com.hackerrank.sample.item.dto.ItemResponse;
import com.hackerrank.sample.item.dto.ItemVariationAttributeResponse;
import com.hackerrank.sample.item.dto.ItemVariationResponse;
import com.hackerrank.sample.item.model.Item;
import com.hackerrank.sample.item.model.ItemAttribute;
import com.hackerrank.sample.item.model.ItemPicture;
import com.hackerrank.sample.item.model.ItemVariation;
import com.hackerrank.sample.item.model.ItemVariationAttribute;
import com.hackerrank.sample.item.model.ItemVariationPicture;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ItemMapperImpl implements ItemMapper {

    @Override
    public ItemResponse toResponse(Item item) {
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
        response.setVariations(toVariationResponseList(item.getVariations()));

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
        if (variation == null) {
            return null;
        }

        ItemVariationResponse response = new ItemVariationResponse();
        response.setVariationCode(variation.getVariationCode());
        response.setAvailableQuantity(variation.getAvailableQuantity());
        response.setPriceAmount(variation.getPriceAmount());
        response.setCurrencyId(variation.getCurrencyId());
        response.setAttributes(toVariationAttributeResponseList(variation.getAttributes()));
        response.setPictureIds(toVariationPictureIdList(variation.getPictures()));
        return response;
    }

    private List<ItemPictureResponse> toPictureResponseList(List<ItemPicture> pictures) {
        if (pictures == null) {
            return new ArrayList<>();
        }

        List<ItemPictureResponse> responses = new ArrayList<>();
        for (ItemPicture picture : pictures) {
            ItemPictureResponse response = new ItemPictureResponse();
            response.setPictureCode(picture.getPictureCode());
            response.setUrl(picture.getUrl());
            response.setPosition(picture.getPosition());
            responses.add(response);
        }
        return responses;
    }

    private List<ItemAttributeResponse> toAttributeResponseList(List<ItemAttribute> attributes) {
        if (attributes == null) {
            return new ArrayList<>();
        }

        List<ItemAttributeResponse> responses = new ArrayList<>();
        for (ItemAttribute attribute : attributes) {
            ItemAttributeResponse response = new ItemAttributeResponse();
            response.setName(attribute.getName());
            response.setValueName(attribute.getValueName());
            responses.add(response);
        }
        return responses;
    }

    private List<ItemVariationResponse> toVariationResponseList(List<ItemVariation> variations) {
        if (variations == null) {
            return new ArrayList<>();
        }

        List<ItemVariationResponse> responses = new ArrayList<>();
        for (ItemVariation variation : variations) {
            responses.add(toVariationResponse(variation));
        }
        return responses;
    }

    private List<ItemVariationAttributeResponse> toVariationAttributeResponseList(List<ItemVariationAttribute> attributes) {
        if (attributes == null) {
            return new ArrayList<>();
        }

        List<ItemVariationAttributeResponse> responses = new ArrayList<>();
        for (ItemVariationAttribute attribute : attributes) {
            ItemVariationAttributeResponse response = new ItemVariationAttributeResponse();
            response.setName(attribute.getName());
            response.setValueName(attribute.getValueName());
            responses.add(response);
        }
        return responses;
    }

    private List<String> toVariationPictureIdList(List<ItemVariationPicture> pictures) {
        if (pictures == null) {
            return new ArrayList<>();
        }

        List<String> pictureIds = new ArrayList<>();
        for (ItemVariationPicture picture : pictures) {
            if (picture.getPicture() != null) {
                pictureIds.add(picture.getPicture().getPictureCode());
            }
        }
        return pictureIds;
    }
}

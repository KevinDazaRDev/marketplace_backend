package com.hackerrank.sample.item.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hackerrank.sample.exception.BadResourceRequestException;
import com.hackerrank.sample.exception.GlobalExceptionHandler;
import com.hackerrank.sample.exception.NoSuchResourceFoundException;
import com.hackerrank.sample.item.dto.ItemAttributeResponse;
import com.hackerrank.sample.item.dto.ItemResponse;
import com.hackerrank.sample.item.dto.ItemVariationAttributeResponse;
import com.hackerrank.sample.item.dto.ItemVariationResponse;
import com.hackerrank.sample.item.dto.VariationDefinitionResponse;
import com.hackerrank.sample.item.service.ItemService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ItemController.class)
@Import(GlobalExceptionHandler.class)
class ItemControllerContractTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ItemService itemService;

    @Test
    void getItemDetail_shouldReturnDetailContract_whenItemExists() throws Exception {
        ItemResponse response = createItemResponse("MLA-ITEM-0001", "iPhone 15 128GB Black");
        when(itemService.getItemDetailById("MLA-ITEM-0001")).thenReturn(response);

        mockMvc.perform(get("/items/{id}", "MLA-ITEM-0001"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("MLA-ITEM-0001"))
                .andExpect(jsonPath("$.attributes[0].technical_name").value("COLOR"))
                .andExpect(jsonPath("$.attributes[0].name").value("Color"))
                .andExpect(jsonPath("$.variations[0].picture_ids[0]").value("PIC-ITEM-0001-FRONT"))
                .andExpect(jsonPath("$.variations[0].attributes[1].name").value("Storage"))
                .andExpect(jsonPath("$.variation_definitions[0].technical_name").value("COLOR"))
                .andExpect(jsonPath("$.variation_definitions[0].name").value("Color"))
                .andExpect(jsonPath("$.variation_definitions[0].value_names[1]").value("Blue"));
    }

    @Test
    void getItemDetail_shouldReturnNotFoundErrorPayload_whenItemDoesNotExist() throws Exception {
        when(itemService.getItemDetailById("MLA-ITEM-9999"))
                .thenThrow(new NoSuchResourceFoundException("No item with given id found."));

        mockMvc.perform(get("/items/{id}", "MLA-ITEM-9999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("No item with given id found."))
                .andExpect(jsonPath("$.path").value("/items/MLA-ITEM-9999"));
    }

    @Test
    void getItemDetail_shouldReturnBadRequestErrorPayload_whenRequestIsInvalid() throws Exception {
        when(itemService.getItemDetailById("MLA-ITEM-BAD"))
                .thenThrow(new BadResourceRequestException("Invalid item id format."));

        mockMvc.perform(get("/items/{id}", "MLA-ITEM-BAD"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid item id format."))
                .andExpect(jsonPath("$.path").value("/items/MLA-ITEM-BAD"));
    }

    @Test
    void getAllItems_shouldReturnListContract_whenItemsExist() throws Exception {
        ItemResponse response1 = createItemResponse("MLA-ITEM-0001", "iPhone 15 128GB Black");
        ItemResponse response2 = createItemResponse("MLA-ITEM-0002", "iPhone 15 256GB Blue");
        when(itemService.getAllItems()).thenReturn(List.of(response1, response2));

        mockMvc.perform(get("/items"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("MLA-ITEM-0001"))
                .andExpect(jsonPath("$[0].variations[0].picture_ids[1]").value("PIC-ITEM-0001-SIDE"))
                .andExpect(jsonPath("$[1].id").value("MLA-ITEM-0002"));
    }

    @Test
    void getAllItems_shouldReturnEmptyArray_whenNoItems() throws Exception {
        when(itemService.getAllItems()).thenReturn(List.of());

        mockMvc.perform(get("/items"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(0));
    }

    private ItemResponse createItemResponse(String id, String title) {
        ItemResponse response = new ItemResponse();
        response.setId(id);
        response.setTitle(title);
        response.setPriceAmount(new BigDecimal("1299.99"));
        response.setCurrencyId("USD");

        ItemAttributeResponse itemAttribute = new ItemAttributeResponse("COLOR", "Color", "Black");
        response.setAttributes(List.of(itemAttribute));

        ItemVariationResponse variation = new ItemVariationResponse();
        variation.setVariationCode("VAR-ITEM-0001-BLACK-128");
        variation.setPriceAmount(new BigDecimal("1299.99"));
        variation.setCurrencyId("USD");
        variation.setPictureIds(List.of("PIC-ITEM-0001-FRONT", "PIC-ITEM-0001-SIDE"));
        variation.setAttributes(List.of(
                new ItemVariationAttributeResponse("COLOR", "Color", "Black"),
                new ItemVariationAttributeResponse("STORAGE", "Storage", "128 GB")
        ));
        response.setVariations(List.of(variation));

        VariationDefinitionResponse definitionColor = new VariationDefinitionResponse();
        definitionColor.setTechnicalName("COLOR");
        definitionColor.setName("Color");
        definitionColor.setValueNames(List.of("Black", "Blue"));

        VariationDefinitionResponse definitionStorage = new VariationDefinitionResponse();
        definitionStorage.setTechnicalName("STORAGE");
        definitionStorage.setName("Storage");
        definitionStorage.setValueNames(List.of("128 GB", "256 GB"));

        response.setVariationDefinitions(List.of(definitionColor, definitionStorage));
        return response;
    }
}
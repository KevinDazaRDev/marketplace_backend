package com.hackerrank.sample.item.service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.hackerrank.sample.exception.NoSuchResourceFoundException;
import com.hackerrank.sample.item.dto.ItemResponse;
import com.hackerrank.sample.item.mapper.ItemMapper;
import com.hackerrank.sample.item.model.Item;
import com.hackerrank.sample.item.repository.ItemRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ItemServiceImplTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private ItemMapper itemMapper;

    @InjectMocks
    private ItemServiceImpl itemService;

    @Test
    void getItemDetailById_shouldReturnMappedDto_whenItemExists() {
        String itemId = "MLA-ITEM-0001";
        Item item = new Item(itemId);
        ItemResponse expectedResponse = new ItemResponse();
        expectedResponse.setId(itemId);

        when(itemRepository.findItemDetailById(itemId)).thenReturn(Optional.of(item));
        when(itemMapper.toResponse(item)).thenReturn(expectedResponse);

        ItemResponse result = itemService.getItemDetailById(itemId);

        assertSame(expectedResponse, result);
        verify(itemRepository).findItemDetailById(itemId);
        verify(itemMapper).toResponse(item);
    }

    @Test
    void getItemDetailById_shouldThrowNotFound_whenItemDoesNotExist() {
        String itemId = "MLA-ITEM-9999";
        when(itemRepository.findItemDetailById(itemId)).thenReturn(Optional.empty());

        assertThrows(NoSuchResourceFoundException.class, () -> itemService.getItemDetailById(itemId));

        verify(itemRepository).findItemDetailById(itemId);
        verifyNoInteractions(itemMapper);
    }

    @Test
    void getItemDetailById_shouldPropagateException_whenRepositoryFails() {
        String itemId = "MLA-ITEM-ERROR";
        RuntimeException expectedException = new RuntimeException("Database error");
        when(itemRepository.findItemDetailById(itemId)).thenThrow(expectedException);

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> itemService.getItemDetailById(itemId));

        assertSame(expectedException, thrown);
        verify(itemRepository).findItemDetailById(itemId);
        verifyNoInteractions(itemMapper);
    }

    @Test
    void getAllItems_shouldReturnMappedList_whenRepositoryReturnsItems() {
        List<Item> items = List.of(new Item("MLA-ITEM-0001"), new Item("MLA-ITEM-0002"));
        ItemResponse response1 = new ItemResponse();
        response1.setId("MLA-ITEM-0001");
        ItemResponse response2 = new ItemResponse();
        response2.setId("MLA-ITEM-0002");
        List<ItemResponse> expectedResponses = List.of(response1, response2);

        when(itemRepository.findAll()).thenReturn(items);
        when(itemMapper.toResponseList(items)).thenReturn(expectedResponses);

        List<ItemResponse> result = itemService.getAllItems();

        assertSame(expectedResponses, result);
        verify(itemRepository).findAll();
        verify(itemMapper).toResponseList(items);
    }

    @Test
    void getAllItems_shouldReturnEmptyList_whenRepositoryReturnsEmpty() {
        List<Item> items = List.of();
        List<ItemResponse> expectedResponses = List.of();

        when(itemRepository.findAll()).thenReturn(items);
        when(itemMapper.toResponseList(items)).thenReturn(expectedResponses);

        List<ItemResponse> result = itemService.getAllItems();

        assertSame(expectedResponses, result);
        verify(itemRepository).findAll();
        verify(itemMapper).toResponseList(items);
    }
}
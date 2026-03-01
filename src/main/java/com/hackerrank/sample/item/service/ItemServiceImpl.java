package com.hackerrank.sample.item.service;

import com.hackerrank.sample.exception.NoSuchResourceFoundException;
import com.hackerrank.sample.item.dto.ItemResponse;
import com.hackerrank.sample.item.mapper.ItemMapper;
import com.hackerrank.sample.item.model.Item;
import com.hackerrank.sample.item.repository.ItemRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("itemService")
public class ItemServiceImpl implements ItemService {

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private ItemMapper itemMapper;

    @Override
    @Transactional(readOnly = true)
    public ItemResponse getItemDetailById(String id) {
        Item item = itemRepository.findItemDetailById(id)
                .orElseThrow(() -> new NoSuchResourceFoundException("No item with given id found."));

        return itemMapper.toResponse(item);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ItemResponse> getAllItems() {
        return itemMapper.toResponseList(itemRepository.findAll());
    }
}

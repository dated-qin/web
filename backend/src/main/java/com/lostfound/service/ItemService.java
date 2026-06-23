package com.lostfound.service;

import com.lostfound.common.PageResult;
import com.lostfound.dto.ItemCreateDTO;
import com.lostfound.dto.ItemQueryDTO;
import com.lostfound.dto.ItemUpdateDTO;
import com.lostfound.entity.Item;

import java.util.Map;

public interface ItemService {
    Item create(Integer userId, ItemCreateDTO dto);
    PageResult<Item> list(ItemQueryDTO query);
    Item detail(Integer id, Integer currentUserId, Integer currentUserRole);
    PageResult<Item> myItems(Integer userId, ItemQueryDTO query);
    void update(Integer id, Integer userId, ItemUpdateDTO dto);
    void delete(Integer id, Integer userId);
    void updateStatus(Integer id, Integer status);
    Map<String, Object> getStats();
}

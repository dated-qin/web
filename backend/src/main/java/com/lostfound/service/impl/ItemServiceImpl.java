package com.lostfound.service.impl;

import com.lostfound.common.PageResult;
import com.lostfound.dto.ItemCreateDTO;
import com.lostfound.dto.ItemQueryDTO;
import com.lostfound.dto.ItemUpdateDTO;
import com.lostfound.entity.Item;
import com.lostfound.exception.BusinessException;
import com.lostfound.mapper.ItemMapper;
import com.lostfound.service.ItemService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ItemServiceImpl implements ItemService {

    private final ItemMapper itemMapper;

    public ItemServiceImpl(ItemMapper itemMapper) {
        this.itemMapper = itemMapper;
    }

    @Override
    public Item create(Integer userId, ItemCreateDTO dto) {
        // §6.1 重复校验：双向模糊匹配 + 24h窗口
        int dup = itemMapper.countDuplicate(userId, dto.getType(), dto.getTitle(), dto.getCategory());
        if (dup > 0) {
            throw new BusinessException("请勿重复发布相似物品");
        }

        Item item = new Item();
        item.setUserId(userId);
        item.setType(dto.getType());
        item.setTitle(dto.getTitle());
        item.setCategory(dto.getCategory());
        item.setLostPlace(dto.getLostPlace());
        item.setDescription(dto.getDescription());
        item.setImageUrl(dto.getImageUrl());
        item.setExpireTime(LocalDateTime.now().plusDays(30));

        itemMapper.insert(item);
        return item;
    }

    @Override
    public PageResult<Item> list(ItemQueryDTO query) {
        int offset = (query.getPage() - 1) * query.getSize();
        List<Item> records = itemMapper.findByCondition(
                query.getType(), query.getCategory(), query.getKeyword(), query.getStatus(), offset, query.getSize());
        long total = itemMapper.countByCondition(query.getType(), query.getCategory(), query.getKeyword(), query.getStatus());
        // 列表不返回手机号
        records.forEach(item -> item.setPublisherPhone(null));
        return new PageResult<>(total, records);
    }

    @Override
    public Item detail(Integer id, Integer currentUserId, Integer currentUserRole) {
        Item item = itemMapper.findById(id);
        if (item == null) {
            throw new BusinessException(404, "物品不存在");
        }
        // 仅管理员或发布者本人可见手机号
        if (currentUserRole != null && currentUserRole == 1 || item.getUserId().equals(currentUserId)) {
            // keep phone
        } else {
            item.setPublisherPhone(null);
        }
        return item;
    }

    @Override
    public PageResult<Item> myItems(Integer userId, ItemQueryDTO query) {
        int offset = (query.getPage() - 1) * query.getSize();
        List<Item> records = itemMapper.findByUserId(userId, query.getStatus(), offset, query.getSize());
        long total = itemMapper.countByUserId(userId, query.getStatus());
        return new PageResult<>(total, records);
    }

    @Override
    public void update(Integer id, Integer userId, ItemUpdateDTO dto) {
        Item item = itemMapper.findById(id);
        if (item == null) {
            throw new BusinessException(404, "物品不存在");
        }
        if (!item.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能编辑自己发布的物品");
        }
        if (item.getStatus() != 0) {
            throw new BusinessException("仅待认领状态的物品可编辑");
        }

        item.setTitle(dto.getTitle());
        item.setCategory(dto.getCategory());
        item.setLostPlace(dto.getLostPlace());
        item.setDescription(dto.getDescription());
        item.setImageUrl(dto.getImageUrl());
        itemMapper.update(item);
    }

    @Override
    public void delete(Integer id, Integer userId) {
        Item item = itemMapper.findById(id);
        if (item == null) {
            throw new BusinessException(404, "物品不存在");
        }
        if (!item.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能删除自己发布的物品");
        }
        if (item.getStatus() != 0) {
            throw new BusinessException("仅待认领状态的物品可删除");
        }
        itemMapper.deleteById(id);
    }

    @Override
    public void updateStatus(Integer id, Integer status) {
        Item item = itemMapper.findById(id);
        if (item == null) {
            throw new BusinessException(404, "物品不存在");
        }
        // 校验前置状态：仅待认领(0) 可变更为其他状态
        if (item.getStatus() != 0) {
            throw new BusinessException("仅待认领状态的物品可修改状态");
        }
        if (status != 1 && status != 2) {
            throw new BusinessException("无效的状态值");
        }
        itemMapper.updateStatus(id, status);
    }

    @Override
    public Map<String, Object> getStats() {
        // 统计：总数、已认领数、待认领数
        long total = itemMapper.countByCondition(null, null, null, null);
        // 简化方案：从数据库中统计不同状态的物品数量
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalItems", total);
        // 通过查询所有记录来统计（简化），生产环境可增加专门的统计SQL
        List<Item> all = itemMapper.findByCondition(null, null, null, null, 0, Integer.MAX_VALUE);
        long claimed = all.stream().filter(i -> i.getStatus() == 1).count();
        long pending = all.stream().filter(i -> i.getStatus() == 0).count();
        stats.put("claimedCount", claimed);
        stats.put("pendingCount", pending);
        return stats;
    }
}

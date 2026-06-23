package com.lostfound.controller;

import com.lostfound.annotation.AdminRequired;
import com.lostfound.common.PageResult;
import com.lostfound.common.Result;
import com.lostfound.dto.ItemCreateDTO;
import com.lostfound.dto.ItemQueryDTO;
import com.lostfound.dto.ItemUpdateDTO;
import com.lostfound.entity.Item;
import com.lostfound.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @PostMapping("/item")
    public Result<Item> create(@RequestAttribute("userId") Integer userId,
                               @Valid @RequestBody ItemCreateDTO dto) {
        Item item = itemService.create(userId, dto);
        return Result.success(item);
    }

    @GetMapping("/item")
    public Result<PageResult<Item>> list(@RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int size,
                                          @RequestParam(required = false) Integer type,
                                          @RequestParam(required = false) String category,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) Integer status) {
        ItemQueryDTO query = new ItemQueryDTO();
        query.setPage(page);
        query.setSize(size);
        query.setType(type);
        query.setCategory(category);
        query.setKeyword(keyword);
        query.setStatus(status);
        PageResult<Item> pageResult = itemService.list(query);
        return Result.success(pageResult);
    }

    @GetMapping("/item/my")
    public Result<PageResult<Item>> myItems(@RequestAttribute("userId") Integer userId,
                                            ItemQueryDTO query) {
        PageResult<Item> page = itemService.myItems(userId, query);
        return Result.success(page);
    }

    @GetMapping("/item/{id}")
    public Result<Item> detail(@PathVariable Integer id,
                               @RequestAttribute(value = "userId", required = false) Integer userId,
                               @RequestAttribute(value = "role", required = false) Integer role) {
        Item item = itemService.detail(id, userId, role);
        return Result.success(item);
    }

    @PutMapping("/item/{id}")
    public Result<?> update(@PathVariable Integer id,
                            @RequestAttribute("userId") Integer userId,
                            @Valid @RequestBody ItemUpdateDTO dto) {
        itemService.update(id, userId, dto);
        return Result.success();
    }

    @AdminRequired
    @PutMapping("/item/{id}/status")
    public Result<?> updateStatus(@PathVariable Integer id,
                                  @RequestBody Map<String, Integer> body) {
        itemService.updateStatus(id, body.get("status"));
        return Result.success();
    }

    @DeleteMapping("/item/{id}")
    public Result<?> delete(@PathVariable Integer id,
                            @RequestAttribute("userId") Integer userId) {
        itemService.delete(id, userId);
        return Result.success();
    }

    @GetMapping("/home/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> stats = itemService.getStats();
        return Result.success(stats);
    }
}

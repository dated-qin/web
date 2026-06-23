package com.lostfound.service;

import com.lostfound.common.PageResult;
import com.lostfound.entity.Announcement;

public interface AnnouncementService {

    PageResult<Announcement> list(Integer status, int page, int size);

    Announcement detail(Integer id);

    Announcement create(Integer adminId, String title, String content);

    void update(Integer id, String title, String content, Integer status);

    void delete(Integer id);
}

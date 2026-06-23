package com.lostfound.service.impl;

import com.lostfound.common.PageResult;
import com.lostfound.entity.Announcement;
import com.lostfound.exception.BusinessException;
import com.lostfound.mapper.AnnouncementMapper;
import com.lostfound.service.AnnouncementService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnnouncementServiceImpl implements AnnouncementService {

    private final AnnouncementMapper announcementMapper;

    public AnnouncementServiceImpl(AnnouncementMapper announcementMapper) {
        this.announcementMapper = announcementMapper;
    }

    @Override
    public PageResult<Announcement> list(Integer status, int page, int size) {
        int offset = (page - 1) * size;
        List<Announcement> records = announcementMapper.findByStatus(status, offset, size);
        long total = announcementMapper.countByStatus(status);
        return new PageResult<>(total, records);
    }

    @Override
    public Announcement detail(Integer id) {
        Announcement announcement = announcementMapper.findById(id);
        if (announcement == null) {
            throw new BusinessException(404, "公告不存在");
        }
        return announcement;
    }

    @Override
    public Announcement create(Integer adminId, String title, String content) {
        Announcement announcement = new Announcement();
        announcement.setTitle(title);
        announcement.setContent(content);
        announcement.setCreateAdminId(adminId);
        announcementMapper.insert(announcement);
        return announcement;
    }

    @Override
    public void update(Integer id, String title, String content, Integer status) {
        Announcement announcement = announcementMapper.findById(id);
        if (announcement == null) {
            throw new BusinessException(404, "公告不存在");
        }
        announcement.setTitle(title);
        announcement.setContent(content);
        announcement.setStatus(status);
        announcementMapper.update(announcement);
    }

    @Override
    public void delete(Integer id) {
        Announcement announcement = announcementMapper.findById(id);
        if (announcement == null) {
            throw new BusinessException(404, "公告不存在");
        }
        announcementMapper.deleteById(id);
    }
}

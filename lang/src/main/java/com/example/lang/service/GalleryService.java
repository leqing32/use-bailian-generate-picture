package com.example.lang.service;

import com.example.lang.entity.ImageGallery;
import com.example.lang.mapper.ImageGalleryMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 图片画廊服务。
 * <p>提供图片生成记录的查询和删除功能。
 * 新增记录由 {@link ChatService#sendMessage} 在生成图片时自动保存。</p>
 */
@Service
public class GalleryService {

    private final ImageGalleryMapper imageGalleryMapper;

    public GalleryService(ImageGalleryMapper imageGalleryMapper) {
        this.imageGalleryMapper = imageGalleryMapper;
    }

    /** 获取用户的图片列表，按时间倒序 */
    public List<ImageGallery> listByUser(Long userId) {
        return imageGalleryMapper.selectByUserId(userId);
    }

    /** 删除图片记录 */
    public boolean deleteById(Long id, Long userId) {
        ImageGallery gallery = imageGalleryMapper.selectById(id);
        if (gallery == null || !gallery.getUserId().equals(userId)) {
            return false;
        }
        imageGalleryMapper.deleteById(id);
        return true;
    }
}

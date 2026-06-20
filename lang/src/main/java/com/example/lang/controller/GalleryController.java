package com.example.lang.controller;

import com.example.lang.dto.ApiResponse;
import com.example.lang.entity.ImageGallery;
import com.example.lang.service.GalleryService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 图片画廊控制器。
 * <p>提供用户已生成图片的浏览和删除功能。
 * 图片记录由 ChatService 在文生图时自动保存到 gallery 表。</p>
 */
@RestController
@RequestMapping("/api/gallery")
@CrossOrigin(origins = "*")
public class GalleryController {

    private final GalleryService galleryService;

    public GalleryController(GalleryService galleryService) {
        this.galleryService = galleryService;
    }

    /**
     * 获取当前用户的图片列表。
     * GET /api/gallery
     */
    @GetMapping
    public ApiResponse<List<ImageGallery>> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<ImageGallery> list = galleryService.listByUser(userId);
        return ApiResponse.ok(list);
    }

    /**
     * 删除指定图片记录。
     * DELETE /api/gallery/{id}
     */
    @DeleteMapping("/{id}")
    public ApiResponse<?> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean ok = galleryService.deleteById(id, userId);
        if (ok) {
            return ApiResponse.ok("删除成功", null);
        }
        return ApiResponse.fail("删除失败，图片不存在或无权操作");
    }
}

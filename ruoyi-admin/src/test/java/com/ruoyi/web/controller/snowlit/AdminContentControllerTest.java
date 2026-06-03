package com.ruoyi.web.controller.snowlit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.ModelMap;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.snowlit.admin.domain.ContentRow;
import com.ruoyi.snowlit.admin.domain.ContentSaveRequest;
import com.ruoyi.snowlit.admin.mapper.AdminContentMapper;
import com.ruoyi.snowlit.admin.service.AdminContentService;

class AdminContentControllerTest
{
    @Test
    void invalidListModuleReturnsBadRequest()
    {
        AdminContentController controller = new AdminContentController(new AdminContentService(new EmptyAdminContentMapper()));

        Object response = controller.list("bad", null, null, null);

        ResponseEntity<?> entity = assertInstanceOf(ResponseEntity.class, response);
        assertEquals(HttpStatus.BAD_REQUEST, entity.getStatusCode());
        AjaxResult body = assertInstanceOf(AjaxResult.class, entity.getBody());
        assertEquals(AjaxResult.Type.WARN.value(), body.get(AjaxResult.CODE_TAG));
    }

    @Test
    void invalidAddModuleReturnsBadRequest()
    {
        AdminContentController controller = new AdminContentController(new AdminContentService(new EmptyAdminContentMapper()));

        Object response = controller.add("bad", new ModelMap());

        ResponseEntity<?> entity = assertInstanceOf(ResponseEntity.class, response);
        assertEquals(HttpStatus.BAD_REQUEST, entity.getStatusCode());
        AjaxResult body = assertInstanceOf(AjaxResult.class, entity.getBody());
        assertEquals(AjaxResult.Type.WARN.value(), body.get(AjaxResult.CODE_TAG));
    }

    @Test
    void addAlbumReturnsSuccess()
    {
        AdminContentController controller = new AdminContentController(new AdminContentService(new SuccessfulAdminContentMapper()));
        ContentSaveRequest request = new ContentSaveRequest();
        request.setModule("albums");

        AjaxResult result = controller.add(request);

        assertEquals(AjaxResult.Type.SUCCESS.value(), result.get(AjaxResult.CODE_TAG));
    }

    @Test
    void invalidViewModuleReturnsBadRequest()
    {
        AdminContentController controller = new AdminContentController(new AdminContentService(new EmptyAdminContentMapper()));

        Object response = controller.view("bad", 1L, null);

        ResponseEntity<?> entity = assertInstanceOf(ResponseEntity.class, response);
        assertEquals(HttpStatus.BAD_REQUEST, entity.getStatusCode());
        AjaxResult body = assertInstanceOf(AjaxResult.class, entity.getBody());
        assertEquals(AjaxResult.Type.WARN.value(), body.get(AjaxResult.CODE_TAG));
    }

    private static class EmptyAdminContentMapper implements AdminContentMapper
    {
        @Override
        public List<ContentRow> selectAlbums(String keyword, String beginTime, String endTime)
        {
            return Collections.emptyList();
        }

        @Override
        public List<ContentRow> selectPhotos(String keyword, String beginTime, String endTime)
        {
            return Collections.emptyList();
        }

        @Override
        public List<ContentRow> selectWishes(String keyword, String beginTime, String endTime)
        {
            return Collections.emptyList();
        }

        @Override
        public List<ContentRow> selectDiaries(String keyword, String beginTime, String endTime)
        {
            return Collections.emptyList();
        }

        @Override
        public List<ContentRow> selectMessages(String keyword, String beginTime, String endTime)
        {
            return Collections.emptyList();
        }

        @Override
        public List<ContentRow> selectMoments(String keyword, String beginTime, String endTime)
        {
            return Collections.emptyList();
        }

        @Override
        public Map<String, Object> selectAlbumDetail(Long id)
        {
            return Collections.emptyMap();
        }

        @Override
        public Map<String, Object> selectPhotoDetail(Long id)
        {
            return Collections.emptyMap();
        }

        @Override
        public Map<String, Object> selectWishDetail(Long id)
        {
            return Collections.emptyMap();
        }

        @Override
        public Map<String, Object> selectDiaryDetail(Long id)
        {
            return Collections.emptyMap();
        }

        @Override
        public Map<String, Object> selectMessageDetail(Long id)
        {
            return Collections.emptyMap();
        }

        @Override
        public Map<String, Object> selectMomentDetail(Long id)
        {
            return Collections.emptyMap();
        }

        @Override
        public int insertAlbum(ContentSaveRequest request)
        {
            return 0;
        }

        @Override
        public int updateAlbum(ContentSaveRequest request)
        {
            return 0;
        }

        @Override
        public int deleteAlbum(Long id)
        {
            return 0;
        }

        @Override
        public int insertPhoto(ContentSaveRequest request)
        {
            return 0;
        }

        @Override
        public int updatePhoto(ContentSaveRequest request)
        {
            return 0;
        }

        @Override
        public int deletePhoto(Long id)
        {
            return 0;
        }

        @Override
        public int insertWish(ContentSaveRequest request)
        {
            return 0;
        }

        @Override
        public int updateWish(ContentSaveRequest request)
        {
            return 0;
        }

        @Override
        public int deleteWish(Long id)
        {
            return 0;
        }

        @Override
        public int insertDiary(ContentSaveRequest request)
        {
            return 0;
        }

        @Override
        public int updateDiary(ContentSaveRequest request)
        {
            return 0;
        }

        @Override
        public int softDeleteDiary(Long id)
        {
            return 0;
        }

        @Override
        public int insertMessage(ContentSaveRequest request)
        {
            return 0;
        }

        @Override
        public int updateMessage(ContentSaveRequest request)
        {
            return 0;
        }

        @Override
        public int softDeleteMessage(Long id)
        {
            return 0;
        }

        @Override
        public int insertMoment(ContentSaveRequest request)
        {
            return 0;
        }

        @Override
        public int updateMoment(ContentSaveRequest request)
        {
            return 0;
        }

        @Override
        public int softDeleteMoment(Long id)
        {
            return 0;
        }
    }

    private static class SuccessfulAdminContentMapper extends EmptyAdminContentMapper
    {
        @Override
        public int insertAlbum(ContentSaveRequest request)
        {
            return 1;
        }
    }
}

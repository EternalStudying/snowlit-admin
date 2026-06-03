package com.ruoyi.snowlit.admin.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.ruoyi.snowlit.admin.domain.ContentRow;
import com.ruoyi.snowlit.admin.domain.ContentSaveRequest;
import com.ruoyi.snowlit.admin.mapper.AdminContentMapper;

class AdminContentServiceTest
{
    @Test
    void rejectsUnknownModule()
    {
        AdminContentService service = new AdminContentService(new EmptyAdminContentMapper());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.selectList("bad", null, null, null));

        assertEquals("内容模块无效", ex.getMessage());
    }

    @Test
    void rejectsUnknownModuleForCrud()
    {
        AdminContentService service = new AdminContentService(new EmptyAdminContentMapper());

        ContentSaveRequest request = request("bad");

        assertThrows(IllegalArgumentException.class, () -> service.insert(request));
        assertThrows(IllegalArgumentException.class, () -> service.update(request));
        assertThrows(IllegalArgumentException.class, () -> service.delete("bad", 1L));
    }

    @Test
    void routesCrudToSupportedModules()
    {
        RecordingAdminContentMapper mapper = new RecordingAdminContentMapper();
        AdminContentService service = new AdminContentService(mapper);

        assertRoutes(service, mapper, "albums", "insertAlbum", "updateAlbum", "deleteAlbum");
        assertRoutes(service, mapper, "photos", "insertPhoto", "updatePhoto", "deletePhoto");
        assertRoutes(service, mapper, "wishes", "insertWish", "updateWish", "deleteWish");
        assertRoutes(service, mapper, "diaries", "insertDiary", "updateDiary", "softDeleteDiary");
        assertRoutes(service, mapper, "messages", "insertMessage", "updateMessage", "softDeleteMessage");
        assertRoutes(service, mapper, "moments", "insertMoment", "updateMoment", "softDeleteMoment");
    }

    private static void assertRoutes(AdminContentService service, RecordingAdminContentMapper mapper, String module,
            String insertCall, String updateCall, String deleteCall)
    {
        ContentSaveRequest request = request(module);
        mapper.reset();
        assertEquals(1, service.insert(request));
        assertEquals(insertCall, mapper.lastCall);

        mapper.reset();
        assertEquals(1, service.update(request));
        assertEquals(updateCall, mapper.lastCall);

        mapper.reset();
        assertEquals(1, service.delete(module, 9L));
        assertEquals(deleteCall, mapper.lastCall);
        assertEquals(Long.valueOf(9L), mapper.lastDeletedId);
    }

    private static ContentSaveRequest request(String module)
    {
        ContentSaveRequest request = new ContentSaveRequest();
        request.setModule(module);
        request.setId(9L);
        return request;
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
        public List<ContentRow> selectMoments(String keyword, String beginTime, String endTime)
        {
            return Collections.emptyList();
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

    private static class RecordingAdminContentMapper extends EmptyAdminContentMapper
    {
        private String lastCall;
        private Long lastDeletedId;
        private int writeCount;

        void reset()
        {
            lastCall = null;
            lastDeletedId = null;
        }

        @Override
        public int insertAlbum(ContentSaveRequest request)
        {
            return record("insertAlbum", null);
        }

        @Override
        public int updateAlbum(ContentSaveRequest request)
        {
            return record("updateAlbum", null);
        }

        @Override
        public int deleteAlbum(Long id)
        {
            return record("deleteAlbum", id);
        }

        @Override
        public int insertPhoto(ContentSaveRequest request)
        {
            return record("insertPhoto", null);
        }

        @Override
        public int updatePhoto(ContentSaveRequest request)
        {
            return record("updatePhoto", null);
        }

        @Override
        public int deletePhoto(Long id)
        {
            return record("deletePhoto", id);
        }

        @Override
        public int insertWish(ContentSaveRequest request)
        {
            return record("insertWish", null);
        }

        @Override
        public int updateWish(ContentSaveRequest request)
        {
            return record("updateWish", null);
        }

        @Override
        public int deleteWish(Long id)
        {
            return record("deleteWish", id);
        }

        @Override
        public int insertDiary(ContentSaveRequest request)
        {
            return record("insertDiary", null);
        }

        @Override
        public int updateDiary(ContentSaveRequest request)
        {
            return record("updateDiary", null);
        }

        @Override
        public int softDeleteDiary(Long id)
        {
            return record("softDeleteDiary", id);
        }

        @Override
        public int insertMessage(ContentSaveRequest request)
        {
            return record("insertMessage", null);
        }

        @Override
        public int updateMessage(ContentSaveRequest request)
        {
            return record("updateMessage", null);
        }

        @Override
        public int softDeleteMessage(Long id)
        {
            return record("softDeleteMessage", id);
        }

        @Override
        public int insertMoment(ContentSaveRequest request)
        {
            return record("insertMoment", null);
        }

        @Override
        public int updateMoment(ContentSaveRequest request)
        {
            return record("updateMoment", null);
        }

        @Override
        public int softDeleteMoment(Long id)
        {
            return record("softDeleteMoment", id);
        }

        private int record(String call, Long id)
        {
            lastCall = call;
            lastDeletedId = id;
            writeCount++;
            return 1;
        }
    }
}

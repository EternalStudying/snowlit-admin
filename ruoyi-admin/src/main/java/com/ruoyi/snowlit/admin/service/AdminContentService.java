package com.ruoyi.snowlit.admin.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ruoyi.snowlit.admin.domain.ContentDetail;
import com.ruoyi.snowlit.admin.domain.ContentRow;
import com.ruoyi.snowlit.admin.domain.ContentSaveRequest;
import com.ruoyi.snowlit.admin.mapper.AdminContentMapper;

@Service
public class AdminContentService
{
    private final AdminContentMapper contentMapper;

    public AdminContentService(AdminContentMapper contentMapper)
    {
        this.contentMapper = contentMapper;
    }

    public List<ContentRow> selectList(String module, String keyword, String beginTime, String endTime)
    {
        if (!StringUtils.hasText(module))
        {
            List<ContentRow> rows = new ArrayList<>();
            rows.addAll(contentMapper.selectAlbums(keyword, beginTime, endTime));
            rows.addAll(contentMapper.selectPhotos(keyword, beginTime, endTime));
            rows.addAll(contentMapper.selectWishes(keyword, beginTime, endTime));
            rows.addAll(contentMapper.selectDiaries(keyword, beginTime, endTime));
            rows.addAll(contentMapper.selectMessages(keyword, beginTime, endTime));
            rows.addAll(contentMapper.selectMoments(keyword, beginTime, endTime));
            rows.sort(Comparator.comparing(ContentRow::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
            return rows;
        }
        switch (module)
        {
            case "albums":
                return contentMapper.selectAlbums(keyword, beginTime, endTime);
            case "photos":
                return contentMapper.selectPhotos(keyword, beginTime, endTime);
            case "wishes":
                return contentMapper.selectWishes(keyword, beginTime, endTime);
            case "diaries":
                return contentMapper.selectDiaries(keyword, beginTime, endTime);
            case "messages":
                return contentMapper.selectMessages(keyword, beginTime, endTime);
            case "moments":
                return contentMapper.selectMoments(keyword, beginTime, endTime);
            default:
                throw new IllegalArgumentException("内容模块无效");
        }
    }

    public boolean isSupportedModule(String module)
    {
        return !StringUtils.hasText(module) || isKnownModule(module);
    }

    public boolean isManageableModule(String module)
    {
        if (!StringUtils.hasText(module))
        {
            return false;
        }
        switch (module)
        {
            case "albums":
            case "photos":
            case "wishes":
            case "diaries":
            case "messages":
            case "moments":
                return true;
            default:
                return false;
        }
    }

    public ContentDetail selectDetail(String module, Long id)
    {
        Map<String, Object> fields;
        switch (module)
        {
            case "albums":
                fields = contentMapper.selectAlbumDetail(id);
                break;
            case "photos":
                fields = contentMapper.selectPhotoDetail(id);
                break;
            case "wishes":
                fields = contentMapper.selectWishDetail(id);
                break;
            case "diaries":
                fields = contentMapper.selectDiaryDetail(id);
                break;
            case "messages":
                fields = contentMapper.selectMessageDetail(id);
                break;
            case "moments":
                fields = contentMapper.selectMomentDetail(id);
                break;
            default:
                throw new IllegalArgumentException("内容模块无效");
        }
        if (fields == null)
        {
            fields = Collections.emptyMap();
        }
        ContentDetail detail = new ContentDetail();
        detail.setModule(module);
        detail.setId(id);
        detail.setFields(new LinkedHashMap<>(fields));
        Object title = fields.get("title");
        if (title == null)
        {
            title = fields.get("caption");
        }
        detail.setTitle(title == null ? "-" : String.valueOf(title));
        return detail;
    }

    public int insert(ContentSaveRequest request)
    {
        String module = requireKnownModule(request == null ? null : request.getModule());
        switch (module)
        {
            case "albums":
                return contentMapper.insertAlbum(request);
            case "photos":
                return contentMapper.insertPhoto(request);
            case "wishes":
                return contentMapper.insertWish(request);
            case "diaries":
                return contentMapper.insertDiary(request);
            case "messages":
                return contentMapper.insertMessage(request);
            case "moments":
                return contentMapper.insertMoment(request);
            default:
                throw new IllegalArgumentException("内容模块无效");
        }
    }

    public int update(ContentSaveRequest request)
    {
        String module = requireKnownModule(request == null ? null : request.getModule());
        switch (module)
        {
            case "albums":
                return contentMapper.updateAlbum(request);
            case "photos":
                return contentMapper.updatePhoto(request);
            case "wishes":
                return contentMapper.updateWish(request);
            case "diaries":
                return contentMapper.updateDiary(request);
            case "messages":
                return contentMapper.updateMessage(request);
            case "moments":
                return contentMapper.updateMoment(request);
            default:
                throw new IllegalArgumentException("内容模块无效");
        }
    }

    public int delete(String module, Long id)
    {
        module = requireKnownModule(module);
        switch (module)
        {
            case "albums":
                return contentMapper.deleteAlbum(id);
            case "photos":
                return contentMapper.deletePhoto(id);
            case "wishes":
                return contentMapper.deleteWish(id);
            case "diaries":
                return contentMapper.softDeleteDiary(id);
            case "messages":
                return contentMapper.softDeleteMessage(id);
            case "moments":
                return contentMapper.softDeleteMoment(id);
            default:
                throw new IllegalArgumentException("内容模块无效");
        }
    }

    private boolean isKnownModule(String module)
    {
        if (!StringUtils.hasText(module))
        {
            return false;
        }
        switch (module)
        {
            case "albums":
            case "photos":
            case "wishes":
            case "diaries":
            case "messages":
            case "moments":
                return true;
            default:
                return false;
        }
    }

    private String requireKnownModule(String module)
    {
        if (!isKnownModule(module))
        {
            throw new IllegalArgumentException("内容模块无效");
        }
        return module;
    }
}

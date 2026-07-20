package com.luvletter.search.service;

import com.luvletter.model.po.Albums;
import com.luvletter.model.po.Artists;
import com.luvletter.model.song.po.Songs;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 异步搜索服务
 * 使用@Async注解实现多线程搜索
 */
@Service
public class AsyncSearchService {

    /**
     * 异步搜索歌曲
     * 使用@Async注解，该方法会在单独的线程中执行
     * 
     * @param keyword 搜索关键词
     * @return 搜索结果
     */
    @Async("searchExecutor")
    public List<Songs> searchSongsAsync(String keyword) {
        // 这里调用实际的搜索逻辑
        // 由于需要访问Elasticsearch客户端，需要注入或传递
        return null; // 实际实现需要注入SearchController或重构代码
    }

    /**
     * 异步搜索专辑
     * 使用@Async注解，该方法会在单独的线程中执行
     * 
     * @param keyword 搜索关键词
     * @return 搜索结果
     */
    @Async("searchExecutor")
    public List<Albums> searchAlbumsAsync(String keyword) {
        // 这里调用实际的搜索逻辑
        return null; // 实际实现需要注入SearchController或重构代码
    }

    /**
     * 异步搜索艺术家
     * 使用@Async注解，该方法会在单独的线程中执行
     * 
     * @param keyword 搜索关键词
     * @return 搜索结果
     */
    @Async("searchExecutor")
    public List<Artists> searchArtistsAsync(String keyword) {
        // 这里调用实际的搜索逻辑
        return null; // 实际实现需要注入SearchController或重构代码
    }
}

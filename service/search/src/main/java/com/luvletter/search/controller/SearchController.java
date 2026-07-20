package com.luvletter.search.controller;


import ch.qos.logback.classic.Logger;
import cn.hutool.json.JSONUtil;
import com.luvletter.model.common.dtos.ResponseResult;
import com.luvletter.model.po.Albums;
import com.luvletter.model.po.Artists;
import com.luvletter.model.song.po.Songs;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpHost;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;


@RestController
@RequestMapping("")
@MapperScan("com.luvletter.model.mapper")
@Slf4j
public class SearchController {

    private RestHighLevelClient client;

    @Autowired
    @Qualifier("searchExecutor")
    private Executor searchExecutor;

    @PostConstruct
    void init() {
        this.client = new RestHighLevelClient(
                RestClient.builder(HttpHost.create("http://192.168.139.128:9200"))
        );
    }

    @PreDestroy
    void close() throws IOException {
        if (this.client != null) {
            this.client.close();
        }
    }

    @GetMapping("/searchKeyword")
    public ResponseResult searchAlbums(@RequestParam(required = false) String keyword) {
        log.info("搜索关键词: {}", keyword);
        
        try {
            // 使用CompletableFuture并行执行三个搜索任务
            CompletableFuture<List<Songs>> songsFuture = CompletableFuture.supplyAsync(
                () -> searchAndHandle("songs", "title", keyword, Songs.class),
                searchExecutor
            );
            
            CompletableFuture<List<Albums>> albumsFuture = CompletableFuture.supplyAsync(
                () -> searchAndHandle("albums", "title", keyword, Albums.class),
                searchExecutor
            );
            
            CompletableFuture<List<Artists>> artistsFuture = CompletableFuture.supplyAsync(
                () -> searchAndHandle("artists", "name", keyword, Artists.class),
                searchExecutor
            );
            
            // 等待所有任务完成
            CompletableFuture.allOf(songsFuture, albumsFuture, artistsFuture).join();
            
            // 获取结果
            List<Songs> songs = songsFuture.get();
            List<Albums> albums = albumsFuture.get();
            List<Artists> artists = artistsFuture.get();
            
            log.info("搜索完成 - 歌曲: {}, 专辑: {}, 艺术家: {}", 
                songs.size(), albums.size(), artists.size());
            
            return ResponseResult.okResult(List.of(songs, artists, albums));
        } catch (Exception e) {
            log.error("搜索失败", e);
            return ResponseResult.errorResult("搜索失败: " + e.getMessage());
        }
    }
    
    private <T> List<T> searchAndHandle(String indexName, String fieldName, String keyword, Class<T> clazz) {
        try {
            SearchRequest request = new SearchRequest(indexName);
            BoolQueryBuilder bool = QueryBuilders.boolQuery();
            bool.must(QueryBuilders.matchQuery(fieldName, keyword));
            request.source().query(bool);
            SearchResponse response = client.search(request, RequestOptions.DEFAULT);
            return handleTypedResponse(response, clazz);
        } catch (IOException e) {
            log.error("搜索索引 {} 失败", indexName, e);
            return new ArrayList<>();
        }
    }

    private <T> List<T> handleTypedResponse(SearchResponse response, Class<T> clazz) {
        List<T> list = new ArrayList<>();
        SearchHits searchHits = response.getHits();
        long total = searchHits.getTotalHits().value;
        log.info("索引 {} 共搜索到 {} 条数据", clazz.getSimpleName(), total);

        SearchHit[] hits = searchHits.getHits();
        for (SearchHit hit : hits) {
            String source = hit.getSourceAsString();
            T result = JSONUtil.toBean(source, clazz);
            log.debug("搜索结果: {}", result);
            if (result != null) {
                list.add(result);
            }
        }
        return list;
    }
}

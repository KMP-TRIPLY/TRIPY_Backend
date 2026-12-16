package com.kmp.Triply.domain.game.service;

import com.kmp.Triply.global.exception.CustomException;
import com.kmp.Triply.global.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;

/**
 * 체험 계정의 "예시 사진으로 제출"에 쓸 한국관광공사 대표 사진을 받아온다.
 *
 * <p>주소는 우리 DB(tourism_spots.thumbnail_url)에서 나오지만, 서버가 남의 주소로 요청을 보내는 일이라
 * 관광공사 이미지 서버만 허용한다(SSRF 방지). 리다이렉트도 따라가지 않는다 —
 * 허용된 호스트가 내부 주소로 돌려보내는 길을 막기 위해서다.
 */
@Slf4j
@Component
public class SamplePhotoFetcher {

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(3);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(8);

    private final long maxBytes;
    private final HttpClient http;

    public SamplePhotoFetcher(@Value("${mission.photo.max-bytes}") long maxBytes) {
        this.maxBytes = maxBytes;
        this.http = HttpClient.newBuilder()
                .connectTimeout(CONNECT_TIMEOUT)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    public byte[] fetch(String url) {
        URI uri = allowedUri(url);
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(REQUEST_TIMEOUT).GET().build();
        try {
            HttpResponse<InputStream> response = http.send(request, HttpResponse.BodyHandlers.ofInputStream());
            try (InputStream body = response.body()) {
                if (response.statusCode() != 200) {
                    log.warn("[sample-photo] 받아오기 실패 status={} host={}", response.statusCode(), uri.getHost());
                    throw new CustomException(ErrorCode.SAMPLE_PHOTO_UNAVAILABLE);
                }
                // 크기 제한보다 1바이트 더 읽어서, 넘으면 MissionPhotoReader 가 거절하게 한다
                return body.readNBytes((int) Math.min(maxBytes + 1, Integer.MAX_VALUE));
            }
        } catch (IOException e) {
            log.warn("[sample-photo] 받아오기 실패 host={} reason={}", uri.getHost(), e.getMessage());
            throw new CustomException(ErrorCode.SAMPLE_PHOTO_UNAVAILABLE);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CustomException(ErrorCode.SAMPLE_PHOTO_UNAVAILABLE);
        }
    }

    /** 관광공사 이미지 서버(visitkorea.or.kr 과 그 하위 도메인)의 http/https 주소만 통과시킨다. */
    static URI allowedUri(String url) {
        URI uri;
        try {
            uri = URI.create(url == null ? "" : url.trim());
        } catch (IllegalArgumentException e) {
            throw new CustomException(ErrorCode.SAMPLE_PHOTO_UNAVAILABLE);
        }
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
        boolean schemeOk = scheme.equals("http") || scheme.equals("https");
        boolean hostOk = host.equals("visitkorea.or.kr") || host.endsWith(".visitkorea.or.kr");
        boolean portOk = uri.getPort() == -1 || uri.getPort() == 80 || uri.getPort() == 443;
        if (!schemeOk || !hostOk || !portOk || uri.getUserInfo() != null) {
            throw new CustomException(ErrorCode.SAMPLE_PHOTO_UNAVAILABLE);
        }
        return uri;
    }
}

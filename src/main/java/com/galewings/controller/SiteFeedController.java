package com.galewings.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.galewings.dto.*;
import com.galewings.dto.input.ReadListFeedDto;
import com.galewings.dto.input.RelatedLinksDto;
import com.galewings.dto.output.FeedUpdate;
import com.galewings.entity.Feed;
import com.galewings.entity.Site;
import com.galewings.entity.SiteFeedCount;
import com.galewings.factory.SiteFactory;
import com.galewings.repository.FeedRepository;
import com.galewings.repository.FunctionCtrlRepository;
import com.galewings.repository.SiteRepository;
import com.galewings.repository.ViewsRepository;
import com.galewings.service.*;
import com.galewings.service.async.QueueUrlReadAsyncService;
import com.galewings.service.async.TitleTagAnalysisAsyncService;
import com.galewings.task.AutoUpdateTask;
import com.google.common.base.Strings;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.FeedException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.validator.routines.UrlValidator;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.*;

/**
 * SiteFeedController
 */
@Slf4j
@RestController
public class SiteFeedController {

    /**
     * SiteRepository
     */
    private final SiteRepository siteRepository;

    /**
     * FeedRepository
     */
    private final FeedRepository feedRepository;

    private final URLService urlService;

    private final AutoUpdateTask autoUpdateTask;

    private final GwDateService gwDateService;

    private final GoogleAlertService googleAlertService;

    private final ViewsRepository viewsRepository;

    private final QueueUrlReadAsyncService queueUrlReadAsyncService;

    private final TitleTagAnalysisAsyncService titleTagAnalysAsyncService;

    private final FeedFactoryService feedFactoryService;

    private final FunctionCtrlRepository functionCtrlRepository;

    private final RssBridgeService rssBridgeService;

    private final FeedFetchService feedFetchService;

    @SuppressWarnings("java:S107")
    public SiteFeedController(SiteRepository siteRepository, FeedRepository feedRepository, URLService urlService, AutoUpdateTask autoUpdateTask, GwDateService gwDateService, GoogleAlertService googleAlertService, ViewsRepository viewsRepository, QueueUrlReadAsyncService queueUrlReadAsyncService, TitleTagAnalysisAsyncService titleTagAnalysAsyncService, FeedFactoryService feedFactoryService, FunctionCtrlRepository functionCtrlRepository, RssBridgeService rssBridgeService, FeedFetchService feedFetchService) {
        this.siteRepository = siteRepository;
        this.feedRepository = feedRepository;
        this.urlService = urlService;
        this.autoUpdateTask = autoUpdateTask;
        this.gwDateService = gwDateService;
        this.googleAlertService = googleAlertService;
        this.viewsRepository = viewsRepository;
        this.queueUrlReadAsyncService = queueUrlReadAsyncService;
        this.titleTagAnalysAsyncService = titleTagAnalysAsyncService;
        this.feedFactoryService = feedFactoryService;
        this.functionCtrlRepository = functionCtrlRepository;
        this.rssBridgeService = rssBridgeService;
        this.feedFetchService = feedFetchService;
    }

    /**
     * 対象サイトのフィードを取得
     *
     * @param uuid サイトUUID
     * @return 対象サイトの未読フィードのデータJSON
     * @throws JsonProcessingException JSON変換失敗
     */
    @GetMapping("/feedlist")
    public List<Feed> getFeedList(@RequestParam(value = "uuid", required = false) String uuid)
            throws JsonProcessingException {

        List<Feed> feeds;
        if (Strings.isNullOrEmpty(uuid)) {
            feeds = feedRepository.getAllFeed();
        } else {
            if (Objects.isNull(viewsRepository.info(uuid))) {
                feeds = feedRepository.getFeed(uuid);
            } else {
                feeds = feedRepository.getViewFeed(uuid);
            }
        }

        if (functionCtrlRepository.get("feed-img").flg.equals("1")) {
            feeds.forEach(feed -> feed.imageUrl = null);
        }

        feeds.forEach(feed -> {
            if (StringUtils.isNotEmpty(feed.translateTitle)) {
                feed.title = "[翻訳]" + feed.translateTitle;
            }
        });

        return feeds;
    }

    /**
     * 対象ページを既読にする
     *
     * @param dto 既読にするページのリンク情報
     */
    @PostMapping(value = "/read")
    public void readFeed(@RequestBody ReadDto dto) {
        feedRepository.updateReadFeed(dto.getLink());
    }

    /**
     * 未読数のカウント
     * <p>
     * viewが指定されている場合は、viewとそれに含まれる各サイトの未読数を返す。
     *
     * @param dto カウント対象のサイトの情報
     * @return 未読数情報リスト
     */
    @PostMapping(value = "/site/countUnread")
    public List<SiteFeedCount> countUnreadSite(@RequestBody CountUnreadSiteDto dto) {
        if (Objects.isNull(viewsRepository.info(dto.uuid))) {
            return List.of(createUnreadSiteCount(dto.uuid, siteRepository.countSiteUnreadFeed(dto.uuid)));
        }

        List<SiteFeedCount> siteCounts = viewsRepository.selectSiteList(dto.uuid).stream()
                .map(site -> createUnreadSiteCount(site.uuid, siteRepository.countSiteUnreadFeed(site.uuid)))
                .toList();

        int totalUnreadCount = siteCounts.stream()
                .mapToInt(count -> count.count)
                .sum();
        List<SiteFeedCount> result = new ArrayList<>(siteCounts);
        result.add(createUnreadSiteCount(dto.uuid, totalUnreadCount));
        return result;
    }

    private SiteFeedCount createUnreadSiteCount(String uuid, int count) {
        SiteFeedCount result = new SiteFeedCount();
        result.uuid = uuid;
        result.count = count;
        return result;
    }

    /**
     * 対象サイトのフィード情報を更新する
     *
     * @param dto 対象サイト情報
     * @return 対象フィード情報
     * @throws IOException   入出力失敗
     * @throws FeedException フィード読み込み失敗
     */
    @PostMapping(value = "/feed/update")
    public String updateFeed(@RequestBody UpdateFeedDto dto) throws IOException, FeedException {

        if (Strings.isNullOrEmpty(dto.getUuid())) {
            autoUpdateTask.allUpdate();

            List<Feed> feeds = feedRepository.getAllFeed();
            List<SiteFeedCount> siteFeedCounts = siteRepository.getSiteFeedCount();
            FeedUpdate feedUpdate = new FeedUpdate();
            feedUpdate.feeds = feeds;
            feedUpdate.siteFeedCounts = siteFeedCounts;

            ObjectMapper mapper = new ObjectMapper();
            return mapper.writeValueAsString(feedUpdate);
        } else {
            Site site = siteRepository.getSite(dto.getUuid());

            if (googleAlertService.isGoogleAlert(site)) {
                googleAlertService.updateFeed(site);
            } else {
                return updateFeed(site);
            }
        }

        return StringUtils.EMPTY;
    }

    /**
     * フィードアップデート
     *
     * @param site サイト情報
     * @return フィード情報
     * @throws FeedException Feed操作失敗例外
     * @throws IOException   入力例外
     */
    private String updateFeed(Site site) throws FeedException, IOException {
        try {

            SyndFeed feed = feedFetchService.fetchFeed(site.xmlUrl);
            feed.getEntries().stream().filter(syndEntry -> !feedRepository.existFeed(syndEntry.getLink()))
                    .map(syndEntry -> feedFactoryService.create(syndEntry, site.uuid))
                    .filter(f -> gwDateService.isRetainedDateAfter(f.publishedDate))
                    .forEach(f -> {
                        try {
                            titleTagAnalysAsyncService.asyncMethod(site, f);
                        } catch (JsonProcessingException e) {
                            log.error("JSON変換失敗", e);
                        }
                        feedRepository.insertEntity(f);
                    });

            if (!feed.getEntries().isEmpty()) {
                siteRepository.updateFeedSuccess(site.uuid);
            }

            List<Feed> feeds = feedRepository.getFeed(site.uuid);

            List<SiteFeedCount> siteFeedCounts = siteRepository.getSiteFeedCount();
            FeedUpdate feedUpdate = new FeedUpdate();
            feedUpdate.feeds = feeds;
            feedUpdate.siteFeedCounts = siteFeedCounts;

            ObjectMapper mapper = new ObjectMapper();
            return mapper.writeValueAsString(feedUpdate);
        } catch (Exception e) {
            URL url = URI.create(site.xmlUrl).toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            int code = conn.getResponseCode();
            if (code != 200) {
                siteRepository.updateFeedFaile(site.uuid, Integer.toString(code));
            }

            log.error("update error.", e);
            throw e;
        }
    }

    /**
     * サイトとそのサイトのRSS情報をDBに登録する
     *
     * @param dto 追加情報
     */
    @PostMapping(value = "/addFeed")
    @Transactional
    public void addSiteFeed(@RequestBody AddFeedDto dto) {
        String[] schemes = {"http", "https"};
        UrlValidator urlValidator = new UrlValidator(schemes, UrlValidator.ALLOW_LOCAL_URLS);
        dto.setLink(StringUtils.trimToEmpty(dto.getLink()));
        if (!urlValidator.isValid(dto.getLink())) {
            throw new IllegalArgumentException("不正なURLです");
        }

        if (rssBridgeService.isRssBridgeDomain(dto.getLink())) {
            addSiteAndFeed(dto.getLink());
            return;
        }

        // xmlの場合の登録
        if (dto.getLink().endsWith(".xml")) {
            addSiteAndFeedXml(dto.getLink());
            return;
        }

        List<String> rssUrlList = searchRssUrlList(dto.getLink());
        if (!rssUrlList.isEmpty()) {
            rssUrlList.forEach(this::addSiteAndFeed);
        }
    }

    @PostMapping(value = "/readAllShowFeed", consumes = MediaType.APPLICATION_JSON_VALUE)
    public String readAllShowFeed(
            @RequestBody ReadAllShowFeedDto readAllShowFeedDto)
            throws JsonProcessingException {

        if (Objects.isNull(viewsRepository.info(readAllShowFeedDto.getIdentifier()))) {
            feedRepository.updateSiteFeedRead(readAllShowFeedDto.getIdentifier());

            List<SiteFeedCount> resultList = siteRepository.getSiteFeedCount();

            ObjectMapper mapper = new ObjectMapper();
            return mapper.writeValueAsString(resultList);
        } else {
            viewsRepository.selectSiteList(readAllShowFeedDto.getIdentifier())
                    .forEach(site -> feedRepository.updateSiteFeedRead(site.uuid));

            ObjectMapper mapper = new ObjectMapper();
            return mapper.writeValueAsString(Collections.emptyList());
        }

    }

    @PostMapping(value = "/readListFeed", consumes = MediaType.APPLICATION_JSON_VALUE)
    public void readListFeed(@RequestBody ReadListFeedDto readListFeedDto) {
        readListFeedDto.urls.forEach(feedRepository::insertReadListQueue);

        // 非同期でURL既読処理を流す
        queueUrlReadAsyncService.asyncMethod();
    }

    @PostMapping(value = "/relatedLinks")
    public List<Feed> relatedLinks(@RequestBody RelatedLinksDto dto) {
        return feedRepository.relatedLinks(dto.link, dto.rate);
    }

    /**
     * サイト内のRSSページへのリンク一覧を取得する
     *
     * @param link サイトリンク
     * @return RSSページへのリンクリスト
     */
    private List<String> searchRssUrlList(String link) {

        if (isRssLink(link)) {
            return List.of(link);
        }

        if (getSyndFeed(link).isPresent()) {
            return List.of(link);
        }

        try {
            String domain = urlService.getUrlDomain(link);

            Document document = Jsoup.connect(link).get();
            Elements elements = document.select(
                    "link[type*='atom+xml'],link[type*='rss+xml'],a[href^='/'],a[href^='" + domain + "']");

            if (!elements.isEmpty()) {
                return elements.stream().map(element -> {
                            if ("link".equals(StringUtils.toRootLowerCase(element.tagName()))) {

                                if (StringUtils.isNotBlank(element.attr("href"))) {
                                    return element.attr("href");
                                } else {
                                    return element.text();
                                }
                            } else if ("a".equals(StringUtils.toRootLowerCase(element.tagName()))) {
                                return element.attr("href");
                            } else {
                                return StringUtils.EMPTY;
                            }
                        }).filter(StringUtils::isNoneBlank)
                        .map(url -> urlService.fixUrl(domain, url)).filter(Optional::isPresent)
                        .map(Optional::get).toList();
            } else {
                return Collections.emptyList();
            }
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }

    private boolean isRssLink(String link) {
        return link.endsWith(".rdf") || link.endsWith(".rss");
    }

    /**
     * フィード情報の取得
     *
     * @param xmlUrl RSSのURL
     * @return フィード情報
     */
    private Optional<SyndFeed> getSyndFeed(String xmlUrl) {
        Optional<SyndFeed> result;

        try {
            SyndFeed syndFeed = feedFetchService.fetchFeed(xmlUrl);
            result = Optional.ofNullable(syndFeed);
        } catch (Exception e) {
            result = Optional.empty();
        }

        return result;
    }

    /**
     * サイト情報とフィード情報を追加する
     *
     * @param url RSSのURL
     */
    private void addSiteAndFeed(String url) {
        try {
            Optional<SyndFeed> syndFeedOptional = getSyndFeed(url);
            syndFeedOptional.ifPresent(syndFeed -> {

                int cnt = siteRepository.countSiteForHtmlUrl(syndFeed.getLink());
                if (0 < cnt) {
                    return;
                }

                Site site = SiteFactory.create(url, syndFeed);

                // サイト追加
                siteRepository.insertEntity(site);

                // フィード追加
                syndFeed.getEntries().stream().distinct()
                        .map(syndEntry -> feedFactoryService.create(syndEntry, site.uuid))
                        .forEach(feedRepository::insertEntity);

                siteRepository.updateFeedSuccess(site.uuid);
            });
        } catch (Exception e) {
            // 特に何もしない
            log.error("追加失敗", e);
        }
    }

    /**
     * サイト情報とフィード情報を追加する
     *
     * @param url RSSのURL
     */
    private void addSiteAndFeedXml(String url) {
        try {
            Optional<SyndFeed> syndFeedOptional = getSyndFeed(url);
            syndFeedOptional.ifPresent(syndFeed -> {

                int cnt = siteRepository.countSiteForHtmlUrl(url);
                if (0 < cnt) {
                    return;
                }

                Site site = SiteFactory.create(url, syndFeed);

                // サイト追加
                siteRepository.insertEntity(site);

                // フィード追加
                syndFeed.getEntries().stream().distinct()
                        .map(syndEntry -> feedFactoryService.create(syndEntry, site.uuid))
                        .forEach(feedRepository::insertEntity);
            });
        } catch (Exception e) {
            // 特に何もしない
            log.error("追加失敗", e);
        }
    }

}

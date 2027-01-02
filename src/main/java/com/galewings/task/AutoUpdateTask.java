package com.galewings.task;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.galewings.dto.GaleWingSiteFeed;
import com.galewings.entity.Feed;
import com.galewings.entity.FeedClassification;
import com.galewings.entity.Site;
import com.galewings.repository.FeedClassificationRepository;
import com.galewings.repository.FeedRepository;
import com.galewings.repository.SiteRepository;
import com.galewings.service.FeedFactoryService;
import com.galewings.service.GoogleAlertService;
import com.galewings.service.GwDateService;
import com.galewings.service.filter.ClassificationResult;
import com.galewings.service.filter.GwRuleBasedNewsClassifier;
import com.galewings.util.stream.Result;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 *
 */
@Slf4j
@Component
public class AutoUpdateTask {

    private final SiteRepository siteRepository;

    private final FeedRepository feedRepository;

    private final GwDateService gwDateService;

    private final GoogleAlertService googleAlertService;

    private final FeedFactoryService feedFactoryService;

    private final GwRuleBasedNewsClassifier gwRuleBasedNewsClassifier;

    private final FeedClassificationRepository feedClassificationRepository;

    public AutoUpdateTask(SiteRepository siteRepository, FeedRepository feedRepository, GwDateService gwDateService, GoogleAlertService googleAlertService, FeedFactoryService feedFactoryService, GwRuleBasedNewsClassifier gwRuleBasedNewsClassifier, FeedClassificationRepository feedClassificationRepository) {
        this.siteRepository = siteRepository;
        this.feedRepository = feedRepository;
        this.gwDateService = gwDateService;
        this.googleAlertService = googleAlertService;
        this.feedFactoryService = feedFactoryService;
        this.gwRuleBasedNewsClassifier = gwRuleBasedNewsClassifier;
        this.feedClassificationRepository = feedClassificationRepository;
    }

    @Scheduled(cron = "${update.scheduler.cron}")
    public void allUpdate() {
        // Googleアラート用の更新
        siteRepository.getAllSite()
                .parallelStream()
                .filter(googleAlertService::isGoogleAlert)
                .forEach(googleAlertService::updateFeed);

        siteRepository.getAllSite()
                .stream()
                .filter(site -> !googleAlertService.isGoogleAlert(site))
                .map(site -> new GaleWingSiteFeed() {
                    @Override
                    public Site getSite() {
                        return site;
                    }

                    @Override
                    public Optional<SyndFeed> getOptionalSyndFeed() {
                        Optional<SyndFeed> result;

                        try {
                            URL url = URI.create(site.xmlUrl).toURL();
                            SyndFeed syndFeed = new SyndFeedInput().build(readUrlToXmlReader(url));
                            result = Optional.ofNullable(syndFeed);
                            siteRepository.updateFeedSuccess(site.uuid);
                        } catch (Exception e) {
                            result = Optional.empty();

                            Result.runCatching(() -> {
                                URL url = URI.create(site.xmlUrl).toURL();
                                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                                int code = conn.getResponseCode();
                                siteRepository.updateFeedFail(site.uuid, code);
                            }).onFailure(e1 -> {
                                log.error(e1.getMessage());
                                siteRepository.updateFeedFail(site.uuid, -1);
                            });

                        }

                        return result;
                    }
                })
                .filter(siteFeed -> siteFeed.getOptionalSyndFeed().isPresent())
                .forEach(siteFeed -> siteFeed.getOptionalSyndFeed().get().getEntries()
                        .stream()
                        .map(syndEntry -> feedFactoryService.create(syndEntry, siteFeed.getSite().uuid))
                        .filter(feed -> !Strings.CS.startsWith(feed.title, "PR："))
                        .filter(feed -> StringUtils.isNotBlank(feed.publishedDate))
                        .filter(feed -> gwDateService.isRetainedDateAfter(feed.publishedDate))
                        .filter(feed -> StringUtils.isNotBlank(feed.link))
                        .filter(feed -> !feedRepository.existFeed(feed.link))
                        .forEach(feed -> {
                            feedRepository.insertEntity(feed);
                            insertFeedClassify(feed);
                        }));
    }

    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Convert Set to JSON
     */
    private final Function<Set<?>, String> convertSetToJson = (Set<?> set) -> {
        try {
            return mapper.writeValueAsString(set);
        } catch (Exception e) {
            return StringUtils.EMPTY;
        }
    };

    /**
     * Convert Map to JSON
     */
    private final Function<Map<String, ?>, String> convertMapToJson = (Map<String, ?> map) -> {
        try {
            return mapper.writeValueAsString(map);
        } catch (Exception e) {
            return StringUtils.EMPTY;
        }
    };

    /**
     * Convert List to JSON
     */
    private final Function<List<String>, String> convertListToJson = (List<String> list) -> {
        try {
            return mapper.writeValueAsString(list);
        } catch (Exception e) {
            return StringUtils.EMPTY;
        }
    };

    /**
     * Insert feed classification
     *
     * @param feed Feed entity
     */
    private void insertFeedClassify(Feed feed) {
        try {
            ClassificationResult classificationResult = gwRuleBasedNewsClassifier.classify(feed);
            FeedClassification feedClassification = new FeedClassification();
            feedClassification.setFeedLink(feed.link);
            feedClassification.setPrimaryCategory(classificationResult.primaryCategory);
            feedClassification.setCategoriesJson(convertSetToJson.apply(classificationResult.categories));
            feedClassification.setScoresJson(convertMapToJson.apply(classificationResult.scores));
            feedClassification.setMatchedRuleIdsJson(convertListToJson.apply(classificationResult.matchedRules));
            feedClassification.setClassifierVersion(gwRuleBasedNewsClassifier.getVersion());
            feedClassification.setClassifiedAt(gwDateService.now().format(GwDateService.DateFormat.SQLITE_DATE_FORMAT.dtf));
            feedClassificationRepository.mergeClassification(feedClassification);
        } catch (Exception e) {
            log.error("insertFeedClassify error:", e);
        }
    }

    private Reader readUrlToXmlReader(URL url) throws IOException {
        return new XmlReader(url.openStream(), "UTF-8", true);
    }


}

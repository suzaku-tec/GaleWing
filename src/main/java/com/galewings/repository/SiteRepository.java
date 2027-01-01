package com.galewings.repository;

import com.galewings.dto.output.SiteLastFeedDto;
import com.galewings.entity.Site;
import com.galewings.entity.SiteFeedCount;
import com.galewings.service.FaviconService;
import com.galewings.service.GwDateService;
import com.galewings.service.GwDateService.DateFormat;
import com.miragesql.miragesql.ClasspathSqlResource;
import com.miragesql.miragesql.SqlManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * SiteRepository
 */
@Repository
@Transactional
public class SiteRepository {

    /**
     * SqlManager
     */
    private final SqlManager sqlManager;

    /**
     * FaviconService
     */
    private final FaviconService faviconUtil;

    private final GwDateService gwDateService;

    private static final String HTML_URL_STR = "htmlUrl";

    public SiteRepository(SqlManager sqlManager, FaviconService faviconUtil, GwDateService gwDateService) {
        this.sqlManager = sqlManager;
        this.faviconUtil = faviconUtil;
        this.gwDateService = gwDateService;
    }

    /**
     * サイト情報取得
     *
     * @param uuid UUID
     * @return サイト情報
     */

    public Site getSite(String uuid) {
        Map<String, String> params = new HashMap<>();
        params.put("uuid", uuid);
        return sqlManager.getSingleResult(Site.class,
                new ClasspathSqlResource("sql/select_site_origin.sql"), params);
    }

    /**
     * 全サイト情報取得
     *
     * @return 全サイト情報リスト
     */

    public List<Site> getAllSite() {
        return sqlManager.getResultList(Site.class, new ClasspathSqlResource(
                "sql/site/select_all_site.sql"));
    }

    /**
     * サイト別フィード件数取得
     *
     * @return サイト別フィード件数リスト
     */

    public List<SiteFeedCount> getSiteFeedCount() {
        return sqlManager.getResultList(SiteFeedCount.class,
                new ClasspathSqlResource("sql/site/select_all_site_count_feed.sql"));
    }

    /**
     * 特定サイトのフィード件数取得
     *
     * @param link リンク
     * @return フィード件数
     */

    public List<SiteFeedCount> getSiteFeedCount(String link) {
        Map<String, String> params = new HashMap<>();
        params.put("link", link);

        return sqlManager.getResultList(SiteFeedCount.class,
                new ClasspathSqlResource("sql/site/select_site_count_for_link.sql"), params);
    }


    public int countSiteForHtmlUrl(String htmlUrl) {
        Map<String, String> params = new HashMap<>();
        params.put(SiteRepository.HTML_URL_STR, htmlUrl);

        return sqlManager.getCount(
                new ClasspathSqlResource("sql/site/select_site_for_htmlUrl.sql"),
                params
        );
    }

    /**
     * サイト情報追加
     *
     * @param outline テキスト情報
     */

    public void insertSite(be.ceau.opml.entity.Outline outline) {
        Map<String, String> params = new HashMap<>();
        params.put(SiteRepository.HTML_URL_STR, outline.getAttribute(SiteRepository.HTML_URL_STR));
        int count = sqlManager.getCount(
                new ClasspathSqlResource("sql/site/select_site_for_htmlUrl.sql"),
                params
        );

        if (0 < count) {
            return;
        }

        var faviconBase64 = faviconUtil.getBase64Favicon(
                outline.getAttribute(SiteRepository.HTML_URL_STR)).orElse(null);

        params = new HashMap<>();
        params.put("uuid", UUID.randomUUID().toString());
        params.put("title", outline.getAttribute("text"));
        params.put(SiteRepository.HTML_URL_STR, outline.getAttribute(SiteRepository.HTML_URL_STR));
        params.put("xmlUrl", outline.getAttribute("xmlUrl"));
        params.put("faviconBase64", faviconBase64);

        sqlManager.executeUpdate(new ClasspathSqlResource("sql/site/insert_site.sql"), params);
    }

    /**
     * サイト情報削除
     *
     * @param uuid UUID
     * @return 実行結果
     */

    public boolean delete(String uuid) {
        Map<String, String> params = new HashMap<>();
        params.put("uuid", uuid);
        int siteDelCnt = sqlManager.executeUpdate(new ClasspathSqlResource("sql/site/delete.sql"),
                params);

        sqlManager.executeUpdate(new ClasspathSqlResource("sql/feed/delete.sql"),
                params);

        return 0 < siteDelCnt;
    }

    /**
     * サイト情報追加
     *
     * @param site サイト情報
     * @return 登録結果
     */

    public int insertEntity(Site site) {
        return sqlManager.insertEntity(site);
    }


    public int updateSiteLastUpdateDate(String uuid, String lastUpdateDate) {

        Map<String, String> param = new HashMap<>();
        param.put("uuid", uuid);
        param.put("lastUpdateDate", lastUpdateDate);

        return sqlManager.executeUpdate(
                new ClasspathSqlResource("sql/site/update_site_lastUpdate.sql"), param);
    }


    public List<SiteLastFeedDto> selectSiteLastFeed() {
        return sqlManager.getResultList(SiteLastFeedDto.class,
                new ClasspathSqlResource("sql/feed/select_last_feed.sql"));
    }


    public int updateFeedUpdateDate(String uuid, String feedUpdateDate, String lastUpdateDateTime) {
        if (gwDateService.checkFormatDate(feedUpdateDate,
                GwDateService.DateFormat.SQLITE_DATE_FORMAT) && gwDateService.checkFormatDate(lastUpdateDateTime, DateFormat.DATE_TIME_COMMON)) {
            Map<String, String> param = new HashMap<>();
            param.put("uuid", uuid);
            param.put("feedUpdateDate", feedUpdateDate);
            param.put("lastUpdateDateTime", lastUpdateDateTime);

            return sqlManager.executeUpdate(
                    new ClasspathSqlResource("sql/site/update_feed_updateDate.sql"), param);
        } else {
            return 0;
        }
    }


    public int updateFeedLastUpdateDate(String uuid, LocalDate ld) {
        String feedUpdateDate = ld.format(DateFormat.SQLITE_DATE_FORMAT.dtf);
        String lastUpdateDateTime = ld.atStartOfDay().format(DateFormat.DATE_TIME_COMMON.dtf);
        return updateFeedUpdateDate(uuid, feedUpdateDate, lastUpdateDateTime);
    }

    public void updateSiteIcon(String uuid, String base64) {
        Map<String, String> param = new HashMap<>();
        param.put("uuid", uuid);
        param.put("base64", base64);
        sqlManager.executeUpdate(new ClasspathSqlResource("sql/site/update_site_icon.sql"), param);
    }

    /**
     * サイトの未読数を取得する
     *
     * @param uuid サイトUUID
     * @return 未読数
     */
    public int countSiteUnreadFeed(String uuid) {
        Map<String, String> param = new HashMap<>();
        param.put("uuid", uuid);
        return sqlManager.getSingleResult(Integer.class, new ClasspathSqlResource("sql/site/count_site_unread_feed.sql"), param);
    }

    /**
     * サイトの更新成功時の情報更新
     *
     * @param uuid サイトUUID
     */
    public void updateFeedSuccess(String uuid) {
        Map<String, String> param = Map.of("uuid", uuid);
        sqlManager.executeUpdate(new ClasspathSqlResource("sql/site/update_feed_success.sql"), param);
    }

    public void updateFeedFaile(String uuid, Integer errorCode) {
        Map<String, Object> param = Map.of("uuid", uuid, "errorCode", errorCode);
        sqlManager.executeUpdate(new ClasspathSqlResource("sql/site/update_feed_faile.sql"), param);
    }
}

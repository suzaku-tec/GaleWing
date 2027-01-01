package com.galewings.repository;

import be.ceau.opml.entity.Outline;
import com.galewings.dto.output.SiteLastFeedDto;
import com.galewings.entity.Site;
import com.galewings.entity.SiteFeedCount;
import com.galewings.service.FaviconService;
import com.galewings.service.GwDateService;
import com.miragesql.miragesql.SqlManager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SiteRepositoryTest {

    @Mock
    SqlManager sqlManager;
    @Mock
    FaviconService faviconUtil;

    @Mock
    GwDateService gwDateService;

    @InjectMocks
    SiteRepository siteRepository;

    @Test
    void testGetSite() {
        Site testSite = new Site();

        when(sqlManager.getSingleResult(any(), any(), any())).thenReturn(testSite);

        Site result = siteRepository.getSite("uuid");
        assertEquals(testSite, result);
    }

    @Test
    void testGetAllSite() {
        List<Object> testSiteList = Collections.singletonList(List.of(new Site()));

        when(sqlManager.getResultList(any(), any())).thenReturn(testSiteList);

        List<Site> result = siteRepository.getAllSite();
        assertEquals(testSiteList, result);
    }

    @Test
    void testGetSiteFeedCount() {
        List<Object> testSiteList = Collections.singletonList(
                List.of(new SiteFeedCount()));

        when(sqlManager.getResultList(any(), any())).thenReturn(testSiteList);

        List<SiteFeedCount> result = siteRepository.getSiteFeedCount();
        assertEquals(testSiteList, result);
    }

    @Test
    void testGetSiteFeedCount2() {
        List<Object> testSiteList = Collections.singletonList(
                List.of(new SiteFeedCount()));

        when(sqlManager.getResultList(any(), any(), any())).thenReturn(testSiteList);

        List<SiteFeedCount> result = siteRepository.getSiteFeedCount("link");
        assertEquals(testSiteList, result);
    }

    @Test
    void testInsertSite() {
        when(sqlManager.getCount(any(), any())).thenReturn(0);
        when(faviconUtil.getBase64Favicon(any())).thenReturn(Optional.empty());
        when(sqlManager.executeUpdate(any(), any())).thenReturn(0);

        Outline testOutline = new Outline(Collections.emptyMap(), Collections.emptyList());

        siteRepository.insertSite(testOutline);

        verify(sqlManager, times(1)).executeUpdate(any(), any());
    }

    @Test
    void testDelete() {
        when(sqlManager.executeUpdate(any(), any())).thenReturn(0);

        boolean result = siteRepository.delete("uuid");
        Assertions.assertFalse(result);
    }

    @Test
    void testInsertEntity() {
        when(sqlManager.insertEntity(any())).thenReturn(0);
        int result = siteRepository.insertEntity(new Site());
        assertEquals(0, result);
    }

    @Test
    void testUpdateSiteLastUpdateDate() {
        when(sqlManager.executeUpdate(any(), any())).thenReturn(0);
        int result = siteRepository.updateSiteLastUpdateDate("uuid", "lastUpdateDate");
        assertEquals(0, result);
    }

    @Test
    void testSelectSiteLastFeed() {
        List<Object> testSlfList = List.of(new SiteLastFeedDto());
        when(sqlManager.getResultList(any(), any())).thenReturn(testSlfList);
        List<SiteLastFeedDto> result = siteRepository.selectSiteLastFeed();
        assertEquals(testSlfList, result);
    }

    @Test
    void testUpdateFeedUpdateDateCheckFormatError() {
        when(gwDateService.checkFormatDate(any(), any())).thenReturn(false);
        int result = siteRepository.updateFeedUpdateDate(null, null, null);
        assertEquals(0, result);
    }

    @Test
    void testUpdateFeedUpdateDate1() {
        when(gwDateService.checkFormatDate(any(), any())).thenReturn(true);
        when(sqlManager.executeUpdate(any(), any())).thenReturn(1);

        int result = siteRepository.updateFeedUpdateDate("test1", "test2", "test3");
        assertEquals(1, result);
    }

    @Test
    void testUpdateFeedUpdateDate2() {
        when(gwDateService.checkFormatDate(any(), any())).thenReturn(true);
        when(sqlManager.executeUpdate(any(), any())).thenReturn(2);

        int result = siteRepository.updateFeedLastUpdateDate("test1", LocalDate.now());
        assertEquals(2, result);
    }

    @Test
    void test_return_0_when_htmlUrl_does_not_exist() {
        // Arrange
        String htmlUrl = "http://example.com";
        int expectedCount = 0;

        // Mock the sqlManager.getCount() method to return 0
        when(sqlManager.getCount(any(), any())).thenReturn(0);

        // Act
        int actualCount = siteRepository.countSiteForHtmlUrl(htmlUrl);

        // Assert
        assertEquals(expectedCount, actualCount);
    }

    @Test
    void test_return_correct_count_when_htmlUrl_exists() {
        // Arrange
        String htmlUrl = "http://example.com";
        int expectedCount = 5;

        // Mock the sqlManager.getCount() method to return expectedCount
        when(sqlManager.getCount(any(), any())).thenReturn(5);

        // Act
        int actualCount = siteRepository.countSiteForHtmlUrl(htmlUrl);

        // Assert
        assertEquals(expectedCount, actualCount);
    }

    @Test
    void test_updateSiteIcon() {
        // Mock the sqlManager.getCount() method to return expectedCount
        when(sqlManager.executeUpdate(any(), any())).thenReturn(1);

        // Act
        siteRepository.updateSiteIcon("", "");

        verify(sqlManager).executeUpdate(any(), any());
    }

    @Test
    void test_countSiteUnreadFeed() {
        when(sqlManager.getSingleResult(any(), any(), any())).thenReturn(1);

        int result = siteRepository.countSiteUnreadFeed("");

        assertEquals(1, result);
    }

    @Test
    void testUpdateFeedSuccess() {
        when(sqlManager.executeUpdate(any(), any())).thenReturn(0);

        siteRepository.updateFeedSuccess("test");

        verify(sqlManager, times(1)).executeUpdate(any(), any());
    }

    @Test
    void testUpdateFeedFail() {
        when(sqlManager.executeUpdate(any(), any())).thenReturn(0);

        siteRepository.updateFeedFail("test-uuid", 500);

        verify(sqlManager, times(1)).executeUpdate(any(), any());
    }

}

//Generated with love by TestMe :) Please report issues and submit feature requests at: http://weirddev.com/forum#!/testme
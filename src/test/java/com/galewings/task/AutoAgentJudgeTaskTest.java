package com.galewings.task;

import com.galewings.config.role.RoleProperties;
import com.galewings.config.role.RoleService;
import com.galewings.dto.TextJudgeResult;
import com.galewings.entity.Agent;
import com.galewings.entity.Feed;
import com.galewings.entity.Settings;
import com.galewings.repository.FeedRepository;
import com.galewings.repository.SettingRepository;
import com.galewings.service.ai.FeedAgentService;
import com.galewings.service.ai.TextJudgeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.*;

class AutoAgentJudgeTaskTest {

    @InjectMocks
    AutoAgentJudgeTask autoAgentJudgeTask;

    @Mock
    FeedRepository feedRepository;

    @Mock
    TextJudgeService textJudgeService;

    @Mock
    FeedAgentService feedAgentService;

    @Mock
    RoleService roleService;

    @Mock
    SettingRepository settingRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void execute() {
        Feed feed = new Feed();
        Agent agent = new Agent();

        Feed recomendedFeed = new Feed();
        recomendedFeed.link = "recommended";
        RoleProperties.Item item = new RoleProperties.Item("test-code", "test-name");

        when(feedRepository.selectFeedToRange(any(), any())).thenReturn(List.of(feed, recomendedFeed));
        when(feedAgentService.selectAllAgent()).thenReturn(List.of(agent));
        when(roleService.findByCode(any())).thenReturn(Optional.of(item));
        when(feedAgentService.selectInterests(any())).thenReturn(List.of("test-interests"));
        when(textJudgeService.createState(any(), any(), any(), any())).thenReturn(new HashMap<>());
        when(textJudgeService.judge(anyMap())).thenReturn(new TextJudgeResult("test", 0.0, 0.0, 0.0, 0.0, 0.0, true));
        when(feedAgentService.selectRecommendFeed(any())).thenReturn(List.of(recomendedFeed));
        Settings settings = new Settings();
        settings.setting = "1";
        when(settingRepository.selectOneFor(any())).thenReturn(settings);
        doNothing().when(feedAgentService).deleteOldAgentRecommendFeed(anyInt());
        doNothing().when(feedAgentService).recommendFeed(any(), any(), any(), anyBoolean());

        autoAgentJudgeTask.execute();

        verify(feedRepository, times(1)).selectFeedToRange(any(), any());
        verify(feedAgentService, times(1)).recommendFeed(any(), any(), any(), anyBoolean());
    }

    @Test
    void executeNumberFormatException() {
        Feed feed = new Feed();
        Agent agent = new Agent();

        Feed recomendedFeed = new Feed();
        recomendedFeed.link = "recommended";
        RoleProperties.Item item = new RoleProperties.Item("test-code", "test-name");

        when(feedRepository.selectFeedToRange(any(), any())).thenReturn(List.of(feed, recomendedFeed));
        when(feedAgentService.selectAllAgent()).thenReturn(List.of(agent));
        when(roleService.findByCode(any())).thenReturn(Optional.of(item));
        when(feedAgentService.selectInterests(any())).thenReturn(List.of("test-interests"));
        when(textJudgeService.createState(any(), any(), any(), any())).thenReturn(new HashMap<>());
        when(textJudgeService.judge(anyMap())).thenReturn(new TextJudgeResult("test", 0.0, 0.0, 0.0, 0.0, 0.0, true));
        when(feedAgentService.selectRecommendFeed(any())).thenReturn(List.of(recomendedFeed));
        Settings settings = new Settings();
        settings.setting = "1";
        when(settingRepository.selectOneFor(any())).thenReturn(settings);

        doThrow(new NumberFormatException()).when(feedAgentService).deleteOldAgentRecommendFeed(anyInt());
        doNothing().when(feedAgentService).recommendFeed(any(), any(), any(), anyBoolean());

        autoAgentJudgeTask.execute();

        verify(feedRepository, times(1)).selectFeedToRange(any(), any());
        verify(feedAgentService, times(1)).recommendFeed(any(), any(), any(), anyBoolean());
    }

    @Test
    void executeException() {
        Feed feed = new Feed();
        Agent agent = new Agent();

        Feed recomendedFeed = new Feed();
        recomendedFeed.link = "recommended";
        RoleProperties.Item item = new RoleProperties.Item("test-code", "test-name");

        when(feedRepository.selectFeedToRange(any(), any())).thenReturn(List.of(feed, recomendedFeed));
        when(feedAgentService.selectAllAgent()).thenReturn(List.of(agent));
        when(roleService.findByCode(any())).thenReturn(Optional.of(item));
        when(feedAgentService.selectInterests(any())).thenReturn(List.of("test-interests"));
        when(textJudgeService.createState(any(), any(), any(), any())).thenReturn(new HashMap<>());
        when(textJudgeService.judge(anyMap())).thenReturn(new TextJudgeResult("test", 0.0, 0.0, 0.0, 0.0, 0.0, true));
        when(feedAgentService.selectRecommendFeed(any())).thenReturn(List.of(recomendedFeed));
        Settings settings = new Settings();
        settings.setting = "1";
        when(settingRepository.selectOneFor(any())).thenReturn(settings);
        doThrow(new RuntimeException("test")).when(feedAgentService).deleteOldAgentRecommendFeed(anyInt());
        doNothing().when(feedAgentService).recommendFeed(any(), any(), any(), anyBoolean());

        autoAgentJudgeTask.execute();

        verify(feedRepository, times(1)).selectFeedToRange(any(), any());
        verify(feedAgentService, times(1)).recommendFeed(any(), any(), any(), anyBoolean());
    }

}
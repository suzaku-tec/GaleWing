package com.galewings.service.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.galewings.dto.ai.agent.CreateAgentDto;
import com.galewings.dto.input.AgentInfoDto;
import com.galewings.entity.Agent;
import com.galewings.entity.Feed;
import com.galewings.repository.FeedAgentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FeedAgentServiceTest {

    @InjectMocks
    FeedAgentService feedAgentService;

    @Mock
    FeedAgentRepository feedAgentRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createAgent() throws JsonProcessingException {
        CreateAgentDto createAgentDto = new CreateAgentDto();
        createAgentDto.interests = List.of("");

        when(feedAgentRepository.createAgent(any(), any())).thenReturn(0);
        when(feedAgentRepository.createInterests(any(), any())).thenReturn(0);

        feedAgentService.createAgent(createAgentDto);

        verify(feedAgentRepository, times(1)).createAgent(any(), any());
        verify(feedAgentRepository, times(1)).createInterests(any(), any());
    }

    @Test
    void selectAllAgent() {
        when(feedAgentRepository.selectAllAgent()).thenReturn(Collections.emptyList());

        List<Agent> result = feedAgentService.selectAllAgent();

        assertEquals(0, result.size());
    }

    @Test
    void selectInterests() {
        when(feedAgentRepository.selectInterests(any())).thenReturn(Collections.emptyList());

        List<String> result = feedAgentService.selectInterests("test-agent");

        assertEquals(0, result.size());
    }

    @Test
    void recommendFeed() {
        when(feedAgentRepository.insertRecommnd(any(), any(), any(), any())).thenReturn(0);

        feedAgentService.recommendFeed("test-agent", "test-feed", "test-link", false);

        verify(feedAgentRepository, times(1)).insertRecommnd(any(), any(), any(), any());
    }

    @Test
    void selectAgent() {
        Agent agent = new Agent();
        when(feedAgentRepository.selectAgent(any())).thenReturn(agent);

        Agent result = feedAgentService.selectAgent("agent");

        assertNotNull(result);
    }

    @Test
    void selectRecommendFeed() {
        when(feedAgentRepository.selectRecommendFeed(any())).thenReturn(Collections.emptyList());

        List<Feed> result = feedAgentService.selectRecommendFeed("agent");

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    void update() {
        AgentInfoDto agentInfoDto = new AgentInfoDto();
        doNothing().when(feedAgentRepository).update(any());

        feedAgentService.update(agentInfoDto);

        verify(feedAgentRepository, times(1)).update(any());
    }

    @Test
    void delete() {
        AgentInfoDto agentInfoDto = new AgentInfoDto();
        doNothing().when(feedAgentRepository).delete(any());

        feedAgentService.delete(agentInfoDto);

        verify(feedAgentRepository, times(1)).delete(any());
    }

    @Test
    void deleteReadFeed() {
        doNothing().when(feedAgentRepository).deleteReadFeed();
        doNothing().when(feedAgentRepository).refreshFeed();

        feedAgentService.deleteReadFeed();

        verify(feedAgentRepository, times(1)).deleteReadFeed();
        verify(feedAgentRepository, times(1)).refreshFeed();
    }

    @Test
    void deleteOldAgentRecommendFeed() {
        doNothing().when(feedAgentRepository).deleteOldAgentRecommendFeed(anyInt());

        feedAgentService.deleteOldAgentRecommendFeed(1);

        verify(feedAgentRepository, times(1)).deleteOldAgentRecommendFeed(anyInt());
    }
}
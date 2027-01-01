package com.galewings.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.galewings.dto.ai.agent.CreateAgentDto;
import com.galewings.dto.input.AgentInfoDto;
import com.galewings.entity.Agent;
import com.galewings.entity.Feed;
import com.miragesql.miragesql.SqlManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FeedAgentRepositoryTest {

    @InjectMocks
    FeedAgentRepository feedAgentRepository;

    @Mock
    SqlManager sqlManager;

    @Mock
    ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createAgent() throws JsonProcessingException {
        CreateAgentDto ca = new CreateAgentDto();

        when(objectMapper.writeValueAsString(any())).thenReturn(null);
        when(sqlManager.executeUpdate(any(), any())).thenReturn(0);

        int result = feedAgentRepository.createAgent("test-id", ca);

        assertEquals(0, result);
    }

    @Test
    void createInterests() {
        when(sqlManager.executeUpdate(any(), any())).thenReturn(0);

        int result = feedAgentRepository.createInterests("test-id", "test-interests");

        assertEquals(0, result);
    }

    @Test
    void selectAllAgent() {
        when(sqlManager.getResultList(any(), any())).thenReturn(Collections.emptyList());

        List<Agent> agents = feedAgentRepository.selectAllAgent();

        assertEquals(0, agents.size());
    }

    @Test
    void insertRecommnd() {
        when(sqlManager.executeUpdate(any(), any())).thenReturn(0);

        int result = feedAgentRepository.insertRecommnd("test-agent-id", "test-feed-id", "test-link", false);

        assertEquals(0, result);
    }

    @Test
    void selectInterests() {
        when(sqlManager.getResultList(any(), any(), any())).thenReturn(Collections.emptyList());

        List<String> interests = feedAgentRepository.selectInterests("test-agent");

        assertEquals(0, interests.size());
    }

    @Test
    void selectAgent() {
        Agent agent = new Agent();
        agent.setAgentId("test-agent");
        agent.setAgentName("test-name");
        agent.setAgentRole("test-role");
        agent.setPersonalityTraits("test-PersonalityTraits");
        when(sqlManager.getSingleResult(any(), any(), any())).thenReturn(agent);

        Agent result = feedAgentRepository.selectAgent("test-agent");

        assertNotNull(result);
        assertEquals(agent, result);
    }

    @Test
    void selectRecommendFeed() {
        when(sqlManager.getResultList(any(), any(), any())).thenReturn(Collections.emptyList());

        List<Feed> feeds = feedAgentRepository.selectRecommendFeed("test-agent");

        assertEquals(0, feeds.size());
    }

    @Test
    void update() {
        when(sqlManager.executeUpdate(any(), any())).thenReturn(0);

        feedAgentRepository.update(new AgentInfoDto());

        verify(sqlManager, times(2)).executeUpdate(any(), any());
    }

    @Test
    void updateInterest() {
        AgentInfoDto agentInfoDto = new AgentInfoDto();
        agentInfoDto.setInterests(List.of("test1", "test2"));
        when(sqlManager.executeUpdate(any(), any())).thenReturn(0);

        feedAgentRepository.update(agentInfoDto);

        verify(sqlManager, times(4)).executeUpdate(any(), any());
    }

    @Test
    void delete() {
        when(sqlManager.executeUpdate(any(), any())).thenReturn(0);
        when(sqlManager.executeUpdate(any(), any())).thenReturn(0);
        when(sqlManager.executeUpdate(any(), any())).thenReturn(0);

        feedAgentRepository.delete(new AgentInfoDto());

        verify(sqlManager, times(3)).executeUpdate(any(), any());
    }

    @Test
    void testDeleteReadFeed() {
        when(sqlManager.executeUpdate(any())).thenReturn(0);

        feedAgentRepository.deleteReadFeed();

        verify(sqlManager, times(1)).executeUpdate(any());
    }

    @Test
    void testRefreshFeed() {
        when(sqlManager.executeUpdate(any())).thenReturn(0);

        feedAgentRepository.refreshFeed();

        verify(sqlManager, times(1)).executeUpdate(any());
    }

    @Test
    void testDeleteOldAgentRecommendFeed() {
        when(sqlManager.executeUpdate(any(), any())).thenReturn(0);

        feedAgentRepository.deleteOldAgentRecommendFeed(LocalDate.now());

        verify(sqlManager, times(1)).executeUpdate(any(), any());
    }

}
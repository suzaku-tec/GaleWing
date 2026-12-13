package com.galewings.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.galewings.ModelMock;
import com.galewings.config.role.RoleService;
import com.galewings.dto.ai.agent.CreateAgentDto;
import com.galewings.dto.ai.agent.PersonalityDto;
import com.galewings.dto.input.AgentInfoDto;
import com.galewings.entity.Agent;
import com.galewings.entity.Feed;
import com.galewings.service.ai.FeedAgentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ui.Model;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FeedAgentTest {

    @InjectMocks
    FeedAgent feedAgent;

    @Mock
    FeedAgentService feedAgentService;

    @Mock
    RoleService roleService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void index() {
        when(roleService.groups()).thenReturn(Collections.emptyMap());
        Model model = new ModelMock();

        String result = feedAgent.index(model);

        assertEquals("agent/create", result);
        assertNotNull(model.getAttribute("items"));
        assertNotNull(model.getAttribute("createAgentDto"));
    }

    @Test
    void create() throws JsonProcessingException {
        CreateAgentDto createAgentDto = new CreateAgentDto();

        String result = feedAgent.create(createAgentDto);

        assertEquals("forward:/feedAgent/", result);
    }

    @Test
    void update() {
        doNothing().when(feedAgentService).update(any());

        feedAgent.update(new AgentInfoDto());

        verify(feedAgentService).update(any());
    }

    @Test
    void delete() {
        doNothing().when(feedAgentService).delete(any());

        feedAgent.delete(new AgentInfoDto());

        verify(feedAgentService).delete(any());
    }

    @Test
    void agentRecommend() {
        when(feedAgentService.selectAllAgent()).thenReturn(Collections.emptyList());
        Model model = new ModelMock();

        String result = feedAgent.agentRecommend(model);

        assertEquals("agent/recommend", result);
        assertNotNull(model.getAttribute("agentList"));
    }

    @Test
    void getRecommendList() {
        when(feedAgentService.selectRecommendFeed(any())).thenReturn(Collections.emptyList());

        List<Feed> result = feedAgent.getRecommendList(new AgentInfoDto());

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    void agentList() {
        when(feedAgentService.selectAllAgent()).thenReturn(Collections.emptyList());
        Model model = new ModelMock();

        String result = feedAgent.agentList(model);

        assertEquals("agent/list", result);
        assertNotNull(model.getAttribute("agentList"));
    }

    @Test
    void getAgentInfo() throws JsonProcessingException {
        Agent agent = new Agent();
        ObjectMapper objectMapper = new ObjectMapper();
        agent.setPersonalityTraits(objectMapper.writeValueAsString(new PersonalityDto()));
        when(feedAgentService.selectAgent(any())).thenReturn(agent);
        AgentInfoDto aid = new AgentInfoDto();

        AgentInfoDto agentInfo = feedAgent.getAgentInfo(aid);

        assertNotNull(agentInfo);
    }

}
package com.galewings.service.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.galewings.dto.ai.agent.CreateAgentDto;
import com.galewings.dto.input.AgentInfoDto;
import com.galewings.entity.Agent;
import com.galewings.entity.Feed;
import com.galewings.repository.FeedAgentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
public class FeedAgentService {

    private final FeedAgentRepository feedAgentRepository;

    public FeedAgentService(FeedAgentRepository feedAgentRepository) {
        this.feedAgentRepository = feedAgentRepository;
    }

    public void createAgent(CreateAgentDto createAgentDto) throws JsonProcessingException {

        String id = UUID.randomUUID().toString();

        feedAgentRepository.createAgent(id, createAgentDto);

        if (createAgentDto.interests != null) {
            createAgentDto.interests.forEach(interest -> feedAgentRepository.createInterests(id, interest));
        }
    }

    public List<Agent> selectAllAgent() {
        return feedAgentRepository.selectAllAgent();
    }

    public List<String> selectInterests(String agentId) {
        return feedAgentRepository.selectInterests(agentId);
    }

    public void recommendFeed(String agentId, String feedId, String link, boolean judge) {
        feedAgentRepository.insertRecommnd(agentId, feedId, link, judge);
    }

    public Agent selectAgent(String agentId) {
        return feedAgentRepository.selectAgent(agentId);
    }

    public List<Feed> selectRecommendFeed(String agentId) {
        return feedAgentRepository.selectRecommendFeed(agentId);
    }

    public void update(AgentInfoDto agentInfoDto) {
        feedAgentRepository.update(agentInfoDto);
    }

    public void delete(AgentInfoDto agentInfoDto) {
        feedAgentRepository.delete(agentInfoDto);
    }

    public void deleteReadFeed() {
        feedAgentRepository.deleteReadFeed();

        feedAgentRepository.refreshFeed();
    }

    public void deleteOldAgentRecommendFeed(int elapsedDays) {

        LocalDate limit = LocalDate.now(ZoneId.systemDefault()).minusDays(elapsedDays);

        feedAgentRepository.deleteOldAgentRecommendFeed(limit);
    }
}

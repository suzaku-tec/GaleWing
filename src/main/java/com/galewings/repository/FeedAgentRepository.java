package com.galewings.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.galewings.controller.FeedAgent;
import com.galewings.dto.ai.agent.CreateAgentDto;
import com.galewings.dto.input.AgentInfoDto;
import com.galewings.entity.Agent;
import com.galewings.entity.Feed;
import com.miragesql.miragesql.ClasspathSqlResource;
import com.miragesql.miragesql.SqlManager;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class FeedAgentRepository {

    private final SqlManager sqlManager;

    private final ObjectMapper objectMapper;

    private static final String COLUMN_AGENT_ID = "agentId";

    public FeedAgentRepository(SqlManager sqlManager, ObjectMapper objectMapper) {
        this.sqlManager = sqlManager;
        this.objectMapper = objectMapper;
    }

    public int createAgent(String id, CreateAgentDto createAgentDto) throws JsonProcessingException {

        Map<String, String> param = new HashMap<>();
        param.put("id", id);
        param.put("personality", objectMapper.writeValueAsString(createAgentDto.personality));
        param.put("agent_role", createAgentDto.role);

        return sqlManager.executeUpdate(new ClasspathSqlResource("sql/feedAgent/createAgent.sql"), param);
    }

    public int createInterests(String id, String interest) {
        Map<String, String> param = new HashMap<>();
        param.put(COLUMN_AGENT_ID, id);
        param.put("interest", interest);

        return sqlManager.executeUpdate(new ClasspathSqlResource("sql/feedAgent/insert_interest.sql"), param);
    }

    public List<Agent> selectAllAgent() {
        return sqlManager.getResultList(Agent.class, new ClasspathSqlResource("sql/feedAgent/select_all_agent.sql"));
    }

    public int insertRecommnd(String agentId, String feedId, String link, Boolean recommended) {
        Map<String, Object> param = new HashMap<>();
        param.put(COLUMN_AGENT_ID, agentId);
        param.put("feedId", feedId);
        param.put("link", link);
        param.put("recommended", recommended);

        return sqlManager.executeUpdate(new ClasspathSqlResource("sql/feedAgent/insert_agent_recommend.sql"), param);
    }

    public List<String> selectInterests(String agentId) {
        Map<String, Object> param = new HashMap<>();
        param.put(COLUMN_AGENT_ID, agentId);

        return sqlManager.getResultList(String.class, new ClasspathSqlResource("sql/feedAgent/select_interests.sql"), param);
    }

    public FeedAgent selectAgent(String agentId) {
        Map<String, Object> param = new HashMap<>();
        param.put(COLUMN_AGENT_ID, agentId);
        return sqlManager.getSingleResult(FeedAgent.class, new ClasspathSqlResource("sql/feedAgent/select_agent.sql"), param);
    }

    public List<Feed> selectRecommendFeed(String agentId) {
        Map<String, Object> param = new HashMap<>();
        param.put(COLUMN_AGENT_ID, agentId);
        return sqlManager.getResultList(Feed.class, new ClasspathSqlResource("sql/feedAgent/select_recommend_feed.sql"), param);
    }

    public int update(AgentInfoDto agentInfoDto) {
        Map<String, Object> param = new HashMap<>();
        param.put(COLUMN_AGENT_ID, agentInfoDto.getAgentId());
        param.put("agentName", agentInfoDto.agentName);
        return sqlManager.executeUpdate(new ClasspathSqlResource("sql/feedAgent/agent_update.sql"), param);
    }

    public void delete(AgentInfoDto agentInfoDto) {
        Map<String, Object> param = new HashMap<>();
        param.put(COLUMN_AGENT_ID, agentInfoDto.getAgentId());
        sqlManager.executeUpdate(new ClasspathSqlResource("sql/feedAgent/agent_delete.sql"), param);
        sqlManager.executeUpdate(new ClasspathSqlResource("sql/feedAgent/agent_delete_interests.sql"), param);
        sqlManager.executeUpdate(new ClasspathSqlResource("sql/feedAgent/agent_delete_feed.sql"), param);
    }
}

package com.galewings.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.galewings.dto.ai.agent.CreateAgentDto;
import com.galewings.dto.input.AgentInfoDto;
import com.galewings.entity.Agent;
import com.galewings.entity.Feed;
import com.galewings.exception.GaleWingsSystemException;
import com.galewings.service.GwDateService;
import com.miragesql.miragesql.ClasspathSqlResource;
import com.miragesql.miragesql.SqlManager;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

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

    public Agent selectAgent(String agentId) {
        Map<String, Object> param = new HashMap<>();
        param.put(COLUMN_AGENT_ID, agentId);
        return sqlManager.getSingleResult(Agent.class, new ClasspathSqlResource("sql/feedAgent/select_agent.sql"), param);
    }

    public List<Feed> selectRecommendFeed(String agentId) {
        Map<String, Object> param = new HashMap<>();
        param.put(COLUMN_AGENT_ID, agentId);
        return sqlManager.getResultList(Feed.class, new ClasspathSqlResource("sql/feedAgent/select_recommend_feed.sql"), param);
    }

    public void update(AgentInfoDto agentInfoDto) {
        try {

            Map<String, Object> param = new HashMap<>();
            param.put(COLUMN_AGENT_ID, agentInfoDto.getAgentId());
            param.put("agentRole", agentInfoDto.role);
            param.put("personalityTraits", objectMapper.writeValueAsString(agentInfoDto.personality));
            sqlManager.executeUpdate(new ClasspathSqlResource("sql/feedAgent/agent_update.sql"), param);

            sqlManager.executeUpdate(new ClasspathSqlResource("sql/feedAgent/delete_agent_all_interest.sql"), param);

            Stream.ofNullable(agentInfoDto.getInterests()).flatMap(List::stream).forEach(interest -> {
                Map<String, String> paramInterest = new HashMap<>();
                paramInterest.put(COLUMN_AGENT_ID, agentInfoDto.getAgentId());
                paramInterest.put("interest", interest);
                sqlManager.executeUpdate(new ClasspathSqlResource("sql/feedAgent/insert_interest.sql"), paramInterest);
            });

        } catch (JsonProcessingException e) {
            throw new GaleWingsSystemException(e);
        }
    }

    public void delete(AgentInfoDto agentInfoDto) {
        Map<String, Object> param = new HashMap<>();
        param.put(COLUMN_AGENT_ID, agentInfoDto.getAgentId());
        sqlManager.executeUpdate(new ClasspathSqlResource("sql/feedAgent/agent_delete.sql"), param);
        sqlManager.executeUpdate(new ClasspathSqlResource("sql/feedAgent/agent_delete_interests.sql"), param);
        sqlManager.executeUpdate(new ClasspathSqlResource("sql/feedAgent/agent_delete_feed.sql"), param);
    }

    public void deleteReadFeed() {
        sqlManager.executeUpdate(new ClasspathSqlResource("sql/feedAgent/delete_read_feed.sql"));
    }

    public void refreshFeed() {
        sqlManager.executeUpdate(new ClasspathSqlResource("sql/feedAgent/delete_refresh_feed.sql"));
    }

    public void deleteOldAgentRecommendFeed(LocalDate target) {
        Map<String, Object> param = new HashMap<>();
        param.put("elapsedDays", target.format(GwDateService.DateFormat.SQLITE_DATE_FORMAT.dtf));
        sqlManager.executeUpdate(new ClasspathSqlResource("sql/feedAgent/delete_old_agent_recommend_feed.sql"), param);
    }
}

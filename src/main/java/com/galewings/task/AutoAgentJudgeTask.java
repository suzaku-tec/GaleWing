package com.galewings.task;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.galewings.config.role.RoleProperties;
import com.galewings.config.role.RoleService;
import com.galewings.dto.TextJudgeResult;
import com.galewings.dto.ai.agent.PersonalityDto;
import com.galewings.entity.Feed;
import com.galewings.entity.Settings;
import com.galewings.repository.FeedRepository;
import com.galewings.repository.SettingRepository;
import com.galewings.service.ai.FeedAgentService;
import com.galewings.service.ai.TextJudgeService;
import com.galewings.util.stream.Result;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

@Component
@Transactional
public class AutoAgentJudgeTask {

    private static final Logger logger = LoggerFactory.getLogger(AutoAgentJudgeTask.class);

    private final FeedRepository feedRepository;

    private final TextJudgeService textJudgeService;

    private final FeedAgentService feedAgentService;

    private final RoleService roleService;

    private final ObjectMapper objectMapper;

    private final SettingRepository settingRepository;

    public AutoAgentJudgeTask(FeedRepository feedRepository, TextJudgeService textJudgeService, FeedAgentService feedAgentService, RoleService roleService, ObjectMapper objectMapper, SettingRepository settingRepository) {
        this.feedRepository = feedRepository;
        this.textJudgeService = textJudgeService;
        this.feedAgentService = feedAgentService;
        this.roleService = roleService;
        this.objectMapper = objectMapper;
        this.settingRepository = settingRepository;
    }

    @Scheduled(cron = "${update.agent.cron}")
    public void execute() {
        feedAgentService.deleteReadFeed();

        Settings agentFeedDeleteLapsedDays = settingRepository.selectOneFor("agent_feed_delete_lapsed_days");
        String setting = agentFeedDeleteLapsedDays.setting;
        try {
            feedAgentService.deleteOldAgentRecommendFeed(Integer.valueOf(setting));
        } catch (NumberFormatException nfe) {
            // 削除出来ないだけで無害なので、ログ出して処理続行
            logger.error("not setting for 'agent_feed_delete_lapsed_days'", nfe);
        }

        LocalDateTime startDateTime = LocalDateTime.of(LocalDate.now(ZoneId.systemDefault()), LocalTime.MIN);
        LocalDateTime endDateTime = LocalDateTime.now(ZoneId.systemDefault());
        List<Feed> feedList = feedRepository.selectFeedToRange(startDateTime, endDateTime);

        List<FeedAgent> list = feedAgentService.selectAllAgent().stream().map(agent -> {
            String roleName = roleService.findByCode(agent.getAgentRole()).map(RoleProperties.Item::name).orElse(StringUtils.EMPTY);
            List<String> interests = feedAgentService.selectInterests(agent.getAgentId());

            PersonalityDto personalityDto = Result.runCatching(() -> objectMapper.readValue(agent.getPersonalityTraits(), PersonalityDto.class)).getOrNull();

            return new FeedAgent(agent.getAgentId(), roleName, interests, personalityDto);
        }).toList();

        List<String> recomendedFeedList = list.stream().map(feedAgent -> feedAgentService.selectRecommendFeed(feedAgent.agentId))
                .flatMap(List::stream).map(feed -> feed.link).toList();

        feedList.stream().filter(feed -> !recomendedFeedList.contains(feed.link)).forEach(feed -> list.forEach(agent -> {
            Map<String, Map<String, ?>> state = textJudgeService.createState(agent.roleName, agent.interests, feed.title, agent.personalityDto);
            TextJudgeResult judge = textJudgeService.judge(state);
            feedAgentService.recommendFeed(agent.agentId, feed.uuid, feed.link, judge.recommended());
        }));
    }

    private record FeedAgent(String agentId, String roleName, List<String> interests, PersonalityDto personalityDto) {
    }
}

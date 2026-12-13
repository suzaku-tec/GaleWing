package com.galewings.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.galewings.annotation.FunctionCtrlAspect;
import com.galewings.config.role.RoleProperties;
import com.galewings.config.role.RoleService;
import com.galewings.dto.ai.agent.CreateAgentDto;
import com.galewings.dto.ai.agent.PersonalityDto;
import com.galewings.dto.input.AgentInfoDto;
import com.galewings.entity.Agent;
import com.galewings.entity.Feed;
import com.galewings.service.ai.FeedAgentService;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RequestMapping("/feedAgent")
@Controller
@FunctionCtrlAspect("feedAgent")
@Transactional
public class FeedAgent {

    private final RoleService roleService;

    private final FeedAgentService feedAgentService;

    private enum PersonalityLevel {
        HIGH("high"),
        MIDDLE("middle"),
        LOW("low"),
        ;

        public final String value;

        PersonalityLevel(String value) {
            this.value = value;
        }
    }

    public FeedAgent(RoleService roleService, FeedAgentService feedAgentService) {
        this.roleService = roleService;
        this.feedAgentService = feedAgentService;
    }

    @RequestMapping(
            value = "/",
            method = {RequestMethod.GET, RequestMethod.POST}
    )
    public String index(Model model) {
        Map<String, RoleProperties.Group> groups = roleService.groups();

        List<RoleProperties.Item> roleList = groups.entrySet().stream().flatMap(e -> e.getValue().items().stream()).toList();

        CreateAgentDto createAgentDto = new CreateAgentDto();
        createAgentDto.role = "";
        createAgentDto.interests = Collections.emptyList();
        createAgentDto.personality = new PersonalityDto();
        createAgentDto.personality.evidenceFocus = PersonalityLevel.MIDDLE.value;
        createAgentDto.personality.principleInquiry = PersonalityLevel.MIDDLE.value;
        createAgentDto.personality.criticalThinking = PersonalityLevel.MIDDLE.value;
        createAgentDto.personality.efficiencyFocus = PersonalityLevel.MIDDLE.value;
        createAgentDto.personality.concretenessFocus = PersonalityLevel.MIDDLE.value;
        createAgentDto.personality.noiseSensitivity = PersonalityLevel.MIDDLE.value;
        createAgentDto.personality.earlyAdopter = PersonalityLevel.MIDDLE.value;
        createAgentDto.personality.nicheCuriosity = PersonalityLevel.MIDDLE.value;
        createAgentDto.personality.practicalOutput = PersonalityLevel.MIDDLE.value;
        createAgentDto.personality.domainDepth = PersonalityLevel.MIDDLE.value;

        model.addAttribute("items", roleList);
        model.addAttribute("createAgentDto", createAgentDto);
        return "agent/create";
    }

    @PostMapping("/agent/create")
    public String create(@ModelAttribute CreateAgentDto createAgentDto) throws JsonProcessingException {
        feedAgentService.createAgent(createAgentDto);
        return "forward:/feedAgent/";
    }

    @PostMapping("/agent/update")
    @ResponseBody
    public void update(@RequestBody AgentInfoDto agentInfoDto) {
        feedAgentService.update(agentInfoDto);
    }

    @PostMapping("/agent/delete")
    @ResponseBody
    public void delete(@RequestBody AgentInfoDto agentInfoDto) {
        feedAgentService.delete(agentInfoDto);
    }

    @GetMapping("/agent/recommend")
    public String agentRecommend(Model model) {
        List<Agent> agents = feedAgentService.selectAllAgent();
        model.addAttribute("agentList", agents);
        return "agent/recommend";
    }

    @PostMapping("/agent/recommend/list")
    @ResponseBody
    public List<Feed> getRecommendList(@RequestBody AgentInfoDto agentInfoDto) {
        return feedAgentService.selectRecommendFeed(agentInfoDto.getAgentId());
    }

    @GetMapping("/agent/list")
    public String agentList(Model model) {
        List<Agent> list = feedAgentService.selectAllAgent();
        Map<String, RoleProperties.Group> groups = roleService.groups();
        List<RoleProperties.Item> roleList = groups.entrySet().stream().flatMap(e -> e.getValue().items().stream()).toList();
        model.addAttribute("items", roleList);
        model.addAttribute("agentList", list);
        return "agent/list";
    }

    @PostMapping("/agent/info")
    @ResponseBody
    public AgentInfoDto getAgentInfo(@RequestBody AgentInfoDto agentInfo) throws JsonProcessingException {
        Agent agent = feedAgentService.selectAgent(agentInfo.getAgentId());

        ObjectMapper mapper = new ObjectMapper();
        PersonalityDto personalityDto = mapper.readValue(agent.getPersonalityTraits(), PersonalityDto.class);

        agentInfo.setAgentId(agent.getAgentId());
        agentInfo.setAgentName(agent.getAgentName());
        agentInfo.setRole(agent.getAgentRole());
        agentInfo.setPersonality(personalityDto);

        List<String> interests = feedAgentService.selectInterests(agentInfo.getAgentId());
        agentInfo.setInterests(interests);

        return agentInfo;
    }

}

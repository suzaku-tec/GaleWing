package com.galewings.dto.input;

import com.galewings.dto.ai.agent.PersonalityDto;
import lombok.Data;

import java.util.List;

@Data
public class AgentInfoDto {
    private String agentId;

    public String agentName;

    public String role;

    public List<String> interests;

    public PersonalityDto personality;
}

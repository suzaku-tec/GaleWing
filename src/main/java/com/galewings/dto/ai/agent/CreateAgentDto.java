package com.galewings.dto.ai.agent;

import lombok.Data;

import java.util.List;

@Data
public class CreateAgentDto {

    public String agentName;

    public String role;

    public List<String> interests;

    public PersonalityDto personality;
}

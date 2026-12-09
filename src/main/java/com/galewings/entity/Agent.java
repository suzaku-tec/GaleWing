package com.galewings.entity;

import com.miragesql.miragesql.annotation.Column;
import lombok.Data;

@Data
public class Agent {
    @Column(name = "agent_id")
    private String agentId;

    @Column(name = "personality_traits")
    private String personalityTraits;

    @Column(name = "agent_role")
    private String agentRole;

    @Column(name = "agent_name")
    private String agentName;

}

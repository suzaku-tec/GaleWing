UPDATE agent
SET personality_traits=/*personalityTraits*/'{"evidenceFocus":"high","principleInquiry":"middle","criticalThinking":"middle","efficiencyFocus":"middle","concretenessFocus":"middle","noiseSensitivity":"middle","earlyAdopter":"middle","nicheCuriosity":"middle","practicalOutput":"middle","domainDepth":"middle"}'::json
, agent_role=/*agentRole*/'111'
WHERE agent_id=/*agentId*/'a572c116-a872-4be2-93df-ee9fe8f35698'

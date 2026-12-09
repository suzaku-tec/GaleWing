package com.galewings.dto.ai.agent;

import lombok.Data;

@Data
public class PersonalityDto {

    /**
     * エビデンス重視度
     */
    public String evidenceFocus;

    /**
     * 原理・構造探究度
     */
    public String principleInquiry;

    /**
     * 批判的・懐疑的思考度
     */
    public String criticalThinking;

    /**
     * 要約・タイパ重視度
     */
    public String efficiencyFocus;

    /**
     * 具体性・実践重視度
     */
    public String concretenessFocus;

    /**
     * ノイズ・商業性への拒否感度
     */
    public String noiseSensitivity;

    /**
     * 最新トレンド志向
     */
    public String earlyAdopter;

    /**
     * ニッチ・独自性志向
     */
    public String nicheCuriosity;

    /**
     * 実利・アウトプット連動度
     */
    public String practicalOutput;

    /**
     * 専門深掘り志向
     */
    public String domainDepth;
}

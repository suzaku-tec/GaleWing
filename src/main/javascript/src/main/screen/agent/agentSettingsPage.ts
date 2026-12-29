import GaleWingApi from "../../api/galeWingApi";
import { InterestBadgeFactory } from "../../components/interestBadgeFactory";
import { ToastNotifier } from "../../components/toastNotifier";

interface Personality {
  evidenceFocus: string | null;
  principleInquiry: string | null;
  criticalThinking: string | null;
  efficiencyFocus: string | null;
  concretenessFocus: string | null;
  noiseSensitivity: string | null;
  earlyAdopter: string | null;
  nicheCuriosity: string | null;
  practicalOutput: string | null;
  domainDepth: string | null;
}

export class AgentSettingsPage {
  private readonly api = GaleWingApi.getInstance();
  private readonly notifier = new ToastNotifier();
  private readonly badges = new InterestBadgeFactory();

  init(): void {
    this.bindInterests();
    this.bindUpdateAgent();
    this.bindDeleteAgent();
    this.bindAgentListChange();
  }

  // --- 要素取得 ---
  private get interestsInput(): HTMLInputElement {
    return document.getElementById('interests') as HTMLInputElement;
  }

  private get interestsBadge(): HTMLElement {
    return document.getElementById('interestsBadge')!;
  }

  private get agentList(): HTMLSelectElement {
    return document.getElementById('agentList') as HTMLSelectElement;
  }

  private get roleSelect(): HTMLSelectElement {
    return document.getElementById('roleItemSelect') as HTMLSelectElement;
  }

  // --- 興味キーワード ---
  private bindInterests(): void {
    this.interestsInput.addEventListener('keydown', this.onInterestsKeydown);
  }

  private onInterestsKeydown = (e: KeyboardEvent): void => {
    if (e.key !== 'Enter') return;
    e.preventDefault();

    const value = this.interestsInput.value;
    if (this.badges.hasText(this.interestsBadge, value)) return;

    this.interestsBadge.appendChild(this.badges.create(value));
    this.interestsInput.value = '';
  };

  // --- 更新 ---
  private bindUpdateAgent(): void {
    document.getElementById('updateAgent')!
      .addEventListener('click', this.onUpdateAgent);
  }

  private onUpdateAgent = async (): Promise<void> => {
    try {
      await this.api.agentUpdate(
        this.agentList.value,
        this.roleSelect.value,
        this.collectInterests(),
        this.collectPersonality()
      );
      this.notifier.show('エージェント情報が更新されました。');
    } catch (error) {
      console.error('Failed to update agent:', error);
      this.notifier.show('エージェント情報の更新に失敗しました。', 'エラー');
    }
  };

  private collectInterests(): string[] {
    return Array.from(document.getElementsByName('interests'))
      .map(el => (el as HTMLInputElement).value);
  }

  private collectPersonality(): Personality {
    return {
      evidenceFocus: this.getRadioValue('evidenceFocus'),
      principleInquiry: this.getRadioValue('principleInquiry'),
      criticalThinking: this.getRadioValue('criticalThinking'),
      efficiencyFocus: this.getRadioValue('efficiencyFocus'),
      concretenessFocus: this.getRadioValue('concretenessFocus'),
      noiseSensitivity: this.getRadioValue('noiseSensitivity'),
      earlyAdopter: this.getRadioValue('earlyAdopter'),
      nicheCuriosity: this.getRadioValue('nicheCuriosity'),
      practicalOutput: this.getRadioValue('practicalOutput'),
      domainDepth: this.getRadioValue('domainDepth')
    };
  }

  private getRadioValue(name: string): string | null {
    const radios = document.getElementsByName(name) as NodeListOf<HTMLInputElement>;
    return Array.from(radios).find(r => r.checked)?.value ?? null;
  }

  // --- 削除 ---
  private bindDeleteAgent(): void {
    document.getElementById('deleteAgent')!
      .addEventListener('click', this.onDeleteAgent);
  }

  private onDeleteAgent = (): void => {
    const agentId = this.agentList.value;
    if (!agentId) {
      alert('Agent ID is required for deletion.');
      return;
    }
    this.api.agentDelete(agentId);
  };

  // --- 選択変更 ---
  private bindAgentListChange(): void {
    this.agentList.addEventListener('change', this.onAgentListChange);
  }

  private onAgentListChange = async (e: Event): Promise<void> => {
    const target = e.target as HTMLSelectElement;
    if (target.value === '') return;

    const agentInfo = await this.api.agentInfo(target.value);
    if (!agentInfo?.data) return;

    this.render(agentInfo.data);
  };

  private render(data: { role: string; interests: string[]; personality: Personality }): void {
    this.roleSelect.value = data.role;
    this.renderInterests(data.interests);
    this.applyPersonality(data.personality);
  }

  private renderInterests(interests: string[] = []): void {
    const badge = this.interestsBadge;

    while (badge.firstChild) {
      badge.removeChild(badge.firstChild);
    }

    interests
      .filter(i => !this.badges.hasText(badge, i))
      .forEach(i => badge.appendChild(this.badges.create(i)));
  }

  private applyPersonality(personality: Personality): void {
    Object.entries(personality).forEach(([name, value]) => {
      if (value == null) return;
      this.setRadioValue(name, value);
    });
  }

  private setRadioValue(name: string, value: string): void {
    const radios = document.getElementsByName(name) as NodeListOf<HTMLInputElement>;
    Array.from(radios)
      .filter(r => r.value === value)
      .forEach(r => (r.checked = true));
  }
}

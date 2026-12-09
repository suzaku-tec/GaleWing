import GaleWingApi from "../../api/galeWingApi";

window.addEventListener('load', () => {
  document.getElementById('interests').addEventListener('keydown', e => {
    if (e.key !== 'Enter') {
      return;
    }

    e.preventDefault();

    const interestsEl = <HTMLInputElement>document.getElementById('interests');
    const interestsBadge = document.getElementById('interestsBadge');

    if (hasTextInChildElements(interestsBadge, interestsEl.value)) {
      return;
    }

    const spanEl = createBadge(interestsEl.value);
    interestsBadge.appendChild(spanEl);
  });

  document.getElementById("createAgent").addEventListener("click", () => {
    const form = document.getElementsByTagName("form")[0];
    form.submit();
  });

  document.getElementById("updateAgent").addEventListener("click", () => {
    const agentId = (<HTMLInputElement>document.getElementById("agentId")).value;
    const role = (<HTMLInputElement>document.getElementById("role")).value;
    const interestsElements = document.getElementsByName("interests");
    const interests = Array.from(interestsElements).map(el => (<HTMLInputElement>el).value);
    const personality = {
      evidenceFocus: (<HTMLInputElement>document.getElementById("evidenceFocus")).value,
      principleInquiry: (<HTMLInputElement>document.getElementById("principleInquiry")).value,
      criticalThinking: (<HTMLInputElement>document.getElementById("criticalThinking")).value,
      efficiencyFocus: (<HTMLInputElement>document.getElementById("efficiencyFocus")).value,
      concretenessFocus: (<HTMLInputElement>document.getElementById("concretenessFocus")).value,
      noiseSensitivity: (<HTMLInputElement>document.getElementById("noiseSensitivity")).value,
      earlyAdopter: (<HTMLInputElement>document.getElementById("earlyAdopter")).value,
      nicheCuriosity: (<HTMLInputElement>document.getElementById("nicheCuriosity")).value,
      practicalOutput: (<HTMLInputElement>document.getElementById("practicalOutput")).value,
      domainDepth: (<HTMLInputElement>document.getElementById("domainDepth")).value
    };
    GaleWingApi.getInstance().agentUpdate(agentId, role, interests, personality);
  });

  document.getElementById("deleteAgent").addEventListener("click", () => {
    const agentId = (<HTMLInputElement>document.getElementById("agentId")).value;
    if (!agentId) {
      alert("Agent ID is required for deletion.");
      return;
    }
    GaleWingApi.getInstance().agentDelete(agentId);
  });

});

function createBadge(value: string): HTMLSpanElement {

  const spanEl = document.createElement("span");
  spanEl.classList.add("badge", "text-bg-primary", "rounded-pill");
  spanEl.innerText = value;
  spanEl.addEventListener("click", e => {
    const target = e.currentTarget as HTMLElement | null;
    target?.remove();
  });

  const hiddenEl = <HTMLInputElement>document.createElement("input");
  hiddenEl.type = "hidden";
  hiddenEl.name = "interests";
  hiddenEl.value = value;
  spanEl.appendChild(hiddenEl);

  return spanEl;
}

function hasTextInChildElements(parent: Element, targetText: string): boolean {
  return Array.from(parent.children).some((child) =>
    child.textContent?.includes(targetText) ?? false
  );
}

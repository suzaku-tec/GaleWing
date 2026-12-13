// import { Toast } from "bootstrap";
// import GaleWingApi from "../../api/galeWingApi";
import { AgentSettingsPage } from "./agentSettingsPage";

window.addEventListener('load', () => {
  new AgentSettingsPage().init();
});

// window.addEventListener('load', () => {
//   document.getElementById('interests').addEventListener('keydown', e => {
//     if (e.key !== 'Enter') {
//       return;
//     }

//     e.preventDefault();

//     const interestsEl = <HTMLInputElement>document.getElementById('interests');
//     const interestsBadge = document.getElementById('interestsBadge');

//     if (hasTextInChildElements(interestsBadge, interestsEl.value)) {
//       return;
//     }

//     const spanEl = createBadge(interestsEl.value);
//     interestsBadge.appendChild(spanEl);
//     interestsEl.value = ''; // Clear the input field after adding the badge
//   });

//   document.getElementById("updateAgent").addEventListener("click", () => {
//     const agentId = (<HTMLSelectElement>document.getElementById("agentList")).value;
//     const role = (<HTMLSelectElement>document.getElementById("roleItemSelect")).value;
//     const interestsElements = document.getElementsByName("interests");
//     const interests = Array.from(interestsElements).map(el => (<HTMLInputElement>el).value);
//     const personality = {
//       evidenceFocus: getRadioSelectedValue("evidenceFocus"),
//       principleInquiry: getRadioSelectedValue("principleInquiry"),
//       criticalThinking: getRadioSelectedValue("criticalThinking"),
//       efficiencyFocus: getRadioSelectedValue("efficiencyFocus"),
//       concretenessFocus: getRadioSelectedValue("concretenessFocus"),
//       noiseSensitivity: getRadioSelectedValue("noiseSensitivity"),
//       earlyAdopter: getRadioSelectedValue("earlyAdopter"),
//       nicheCuriosity: getRadioSelectedValue("nicheCuriosity"),
//       practicalOutput: getRadioSelectedValue("practicalOutput"),
//       domainDepth: getRadioSelectedValue("domainDepth")
//     };
//     GaleWingApi.getInstance().agentUpdate(agentId, role, interests, personality).then(() => {
//       showToast("エージェント情報が更新されました。");
//     }).catch((error) => {
//       console.error("Failed to update agent:", error);
//       showToast("エージェント情報の更新に失敗しました。", "エラー");
//     });
//   });

//   document.getElementById("deleteAgent").addEventListener("click", () => {
//     const agentId = (<HTMLSelectElement>document.getElementById("agentList")).value;
//     if (!agentId) {
//       alert("Agent ID is required for deletion.");
//       return;
//     }
//     GaleWingApi.getInstance().agentDelete(agentId);
//   });

//   document.getElementById("agentList").addEventListener("change", async (e) => {
//     const target = e.target as HTMLSelectElement | null;
//     if (!target || target.value === "") {
//       return;
//     }

//     const agentId = target.value;
//     const agentInfo = await GaleWingApi.getInstance().agentInfo(agentId);

//     if (agentInfo && agentInfo.data) {
//       const { role, interests, personality } = agentInfo.data;
//       (<HTMLSelectElement>document.getElementById("roleItemSelect")).value = role;

//       if (interests && interests.length > 0) {
//         interests.forEach(interest => {
//           const interestsBadge = document.getElementById('interestsBadge');
//           if (interestsBadge && !hasTextInChildElements(interestsBadge, interest)) {
//             const spanEl = createBadge(interest);
//             interestsBadge.appendChild(spanEl);
//           }
//         });
//       }

//       setRadioGroupValue("evidenceFocus", personality.evidenceFocus);
//       setRadioGroupValue("principleInquiry", personality.principleInquiry);
//       setRadioGroupValue("criticalThinking", personality.criticalThinking);
//       setRadioGroupValue("efficiencyFocus", personality.efficiencyFocus);
//       setRadioGroupValue("concretenessFocus", personality.concretenessFocus);
//       setRadioGroupValue("noiseSensitivity", personality.noiseSensitivity);
//       setRadioGroupValue("earlyAdopter", personality.earlyAdopter);
//       setRadioGroupValue("nicheCuriosity", personality.nicheCuriosity);
//       setRadioGroupValue("practicalOutput", personality.practicalOutput);
//       setRadioGroupValue("domainDepth", personality.domainDepth);
//     }

//   });
// });

// function setRadioGroupValue(name: string, value: string): void {
//   const radioButtons = document.getElementsByName(name) as NodeListOf<HTMLInputElement>;
//   radioButtons.forEach(radio => {
//     if (radio.value === value) {
//       radio.checked = true;
//     }
//   });
// }

// function getRadioSelectedValue(name: string): string | null {
//   const radioButtons = document.getElementsByName(name) as NodeListOf<HTMLInputElement>;
//   for (const radio of radioButtons) {
//     if (radio.checked) {
//       return radio.value;
//     }
//   }
//   return null;
// }

// function createBadge(value: string): HTMLSpanElement {

//   const spanEl = document.createElement("span");
//   spanEl.classList.add("badge", "text-bg-primary", "rounded-pill");
//   spanEl.innerText = value;
//   spanEl.addEventListener("click", e => {
//     const target = e.currentTarget as HTMLElement | null;
//     target?.remove();
//   });

//   const hiddenEl = <HTMLInputElement>document.createElement("input");
//   hiddenEl.type = "hidden";
//   hiddenEl.name = "interests";
//   hiddenEl.value = value;
//   spanEl.appendChild(hiddenEl);

//   return spanEl;
// }

// function hasTextInChildElements(parent: Element, targetText: string): boolean {
//   return Array.from(parent.children).some((child) =>
//     child.textContent?.includes(targetText) ?? false
//   );
// }

// function showToast(message: string, title = '通知') {
//   const container = document.getElementById('toastContainer');

//   const toastEl = document.createElement('div');
//   toastEl.className = 'toast';
//   toastEl.setAttribute('role', 'alert');
//   toastEl.setAttribute('aria-live', 'assertive');
//   toastEl.setAttribute('aria-atomic', 'true');
//   toastEl.innerHTML = `
//     <div class="toast-header">
//       <strong class="me-auto">${title}</strong>
//       <button type="button" class="btn-close" data-bs-dismiss="toast" aria-label="閉じる"></button>
//     </div>
//     <div class="toast-body">${message}</div>
//   `;

//   container.appendChild(toastEl);
//   const toast = new Toast(toastEl);
//   toast.show();

//   toastEl.addEventListener('hidden.bs.toast', () => toastEl.remove());
// }

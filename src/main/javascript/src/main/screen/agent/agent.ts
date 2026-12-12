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
    interestsEl.value = ''; // Clear the input field after adding the badge
  });

  document.getElementById("createAgent").addEventListener("click", () => {
    const form = document.getElementsByTagName("form")[0];
    form.submit();
  });

});

function createBadge(value: string): HTMLSpanElement {

  const spanEl = document.createElement("span");
  spanEl.style = "cursor: pointer;";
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

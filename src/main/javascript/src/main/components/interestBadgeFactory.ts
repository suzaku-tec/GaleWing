export class InterestBadgeFactory {
  create(value: string): HTMLSpanElement {
    const span = document.createElement('span');
    span.classList.add('badge', 'text-bg-primary', 'rounded-pill');
    span.textContent = value;

    span.addEventListener('click', () => span.remove());

    const hidden = document.createElement('input');
    hidden.type = 'hidden';
    hidden.name = 'interests';
    hidden.value = value;
    span.appendChild(hidden);

    return span;
  }

  hasText(parent: Element, text: string): boolean {
    return Array.from(parent.children)
      .some(child => child.textContent?.includes(text) ?? false);
  }
}

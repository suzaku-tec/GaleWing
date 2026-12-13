import { Toast } from "bootstrap";

export class ToastNotifier {
  private container: HTMLElement;

  constructor(containerId = 'toastContainer') {
    const el = document.getElementById(containerId);
    if (!el) throw new Error(`#${containerId} が見つかりません`);
    this.container = el;
  }

  show(message: string, title = '通知'): void {
    const toastEl = this.createToastElement(message, title);
    this.container.appendChild(toastEl);

    const toast = new Toast(toastEl);
    toast.show();

    toastEl.addEventListener('hidden.bs.toast', () => toastEl.remove());
  }

  private createToastElement(message: string, title: string): HTMLElement {
    const toastEl = document.createElement('div');
    toastEl.className = 'toast';
    toastEl.setAttribute('role', 'alert');
    toastEl.setAttribute('aria-live', 'assertive');
    toastEl.setAttribute('aria-atomic', 'true');

    const header = document.createElement('div');
    header.className = 'toast-header';
    header.innerHTML = `
      <strong class="me-auto"></strong>
      <button type="button" class="btn-close" data-bs-dismiss="toast" aria-label="閉じる"></button>
    `;
    header.querySelector('strong')!.textContent = title;

    const body = document.createElement('div');
    body.className = 'toast-body';
    body.textContent = message;

    toastEl.append(header, body);
    return toastEl;
  }
}

import axios from 'axios';
import { IElementEvent } from './elementEvent';
import { getSite } from '../screen/siteList';
import 'bootstrap/dist/css/bootstrap.min.css'
import eModal from 'emodal'
export default class ReadAllShowFeed implements IElementEvent {

  execute(): void {
    const element = <HTMLInputElement>document.getElementById('identifier');
    const identifier = element.value;
    const uri = new URL(window.location.href);
    console.log('identifier: ', identifier);

    eModal.confirm({
      title: '確認',
      message: '全ての未読記事を既読にします。よろしいですか？',
    }).then(() => {
      axios
        .post(uri.origin + '/readAllShowFeed', {
          identifier: identifier,
        })
        .catch((error) => console.error(error))
        .finally(() => {
          const site = getSite(identifier);
          if (site && site.next) {
            const anchor = <HTMLAnchorElement>site.next;
            location.href = anchor.href;
          } else {
            location.reload();
          }
        });
    }).catch(() => {
      console.log('キャンセルされました。');
    });

  }

  updateSiteFeedCount(data: [{ uuid: string; title: string; count: number }]) {
    data.forEach((d) => {
      const cntEl = document.getElementById(d.uuid + '_count')!;
      cntEl.innerText = d.count.toString();
    });
  }

}
